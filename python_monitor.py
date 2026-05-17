#!/usr/bin/env python3
"""
Personal Finance Tracker - SMS Simulator & Monitor
Simulates the Android SMS reader service using real Bank of India (BOI) SMS formats.

Usage:
  python python_monitor.py --once                         # Single health check
  python python_monitor.py --simulate-sms                 # Parse & send simulated bank SMS
  python python_monitor.py --seed --count 30              # Seed N days of transactions
  python python_monitor.py --interval 10 --simulate-sms  # Continuous SMS simulation
"""

import requests
import json
import time
import re
import sys
import random
from datetime import datetime, timedelta
from typing import Dict, List, Optional, Tuple
import logging

# Logging config
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(levelname)s - %(message)s',
    handlers=[
        logging.FileHandler('finance_monitor.log', encoding='utf-8'),
        logging.StreamHandler(sys.stdout)
    ]
)

# ─────────────────────────────────────────────────────────────────────────────
# Real Bank of India SMS Templates (from user's actual SMS examples)
# ─────────────────────────────────────────────────────────────────────────────

REAL_BOI_SMS_SAMPLES = [
    "BOI -  Rs.1.00 Credited to your Ac XX6208 on 28-03-26 by UPI ref No.642993420876.Avl Bal 96.22",
    "BOI -  Rs.5000.00 Credited to your Ac XX6208 on 29-03-26 by UPI ref No.608818888717.Avl Bal 5096.22",
    "Rs.430.00 debited A/cXX6208 and credited to ZEPTO MARKETPLACE PRIVATE LIMITED via UPI Ref No 121006513323 on 03Apr26. Call 18001031906, if not done by you. -BOI",
    "BOI -  Rs.200.00 Credited to your Ac XX6208 on 04-04-26 by UPI ref No.609456331378.Avl Bal 3265.22",
    "Rs.500.00 debited A/cXX6208 and credited to ARUL  GUPTA via UPI Ref No 121268730760 on 08Apr26. Call 18001031906, if not done by you. -BOI",
    "BOI -  Rs.500.00 Credited to your Ac XX6208 on 08-04-26 by UPI ref No.109553559634.Avl Bal 2265.22",
    "BOI -  Rs.50.00 Credited to your Ac XX6208 on 16-04-26 by UPI ref No.610617402921.Avl Bal 1175.62",
]

# Synthetic SMS templates for simulation
DEBIT_TEMPLATES = [
    # BOI
    "Rs.{amount} debited A/cXX6208 and credited to {merchant} via UPI Ref No {ref} on {date}. Call 18001031906, if not done by you. -BOI",
    "BOI - Rs.{amount} debited from your A/c XX6208 on {date}. UPI Ref: {ref}. Info: {merchant}. Avl Bal {bal}",
    # SBI
    "SBI: INR {amount} debited from A/c XXXX1234 on {date}. UPI Ref: {ref}. Avail Bal: INR {bal}",
    # HDFC
    "Rs.{amount} spent on HDFC Bank Credit Card XX1234 at {merchant} on {date}. Avl bal: Rs.{bal}",
    # ICICI
    "ICICI Bank: Rs {amount} debited from your a/c XX5678 on {date}. UPI:{merchant}. Ref: {ref}"
]

CREDIT_TEMPLATES = [
    # BOI
    "BOI -  Rs.{amount} Credited to your Ac XX6208 on {date} by UPI ref No.{ref}.Avl Bal {bal}",
    # Income/Salary Statements
    "SBI: INR {amount} credited to A/c XXXX1234 on {date} towards SALARY {merchant}. Avail Bal: INR {bal}",
    "HDFC Bank: Salary of Rs.{amount} has been credited to your A/c XX1234 on {date}. Avl bal: Rs.{bal}",
    "ICICI Bank: Acct XX5678 credited with Rs {amount} on {date} Info: NEFT-{merchant}. Bal: {bal}"
]

MERCHANTS = {
    "Food": ["SWIGGY", "ZOMATO", "ZEPTO MARKETPLACE PRIVATE LIMITED", "BLINKIT", "DOMINOS", "KFC INDIA"],
    "Transport": ["OLA CABS", "UBER INDIA", "RAPIDO", "IXIGO TRAINS", "IRCTC"],
    "Shopping": ["AMAZON SELLER SERVICES", "FLIPKART INTERNET PVT LTD", "MYNTRA DESIGNS", "MEESHO"],
    "Entertainment": ["NETFLIX INDIA", "HOTSTAR", "SPOTIFY AB", "BOOKMYSHOW"],
    "Utilities": ["TATA POWER", "MAHANAGAR GAS", "AIRTEL PAYMENTS", "JIOMART"],
    "Healthcare": ["APOLLO PHARMACY", "PRACTO TECHNOLOGIES", "PHARMEASY", "NETMEDS"],
    "Education": ["UNACADEMY", "BYJU RAVEENDRAN", "UDEMY INC", "COURSERA"],
}

INCOME_SOURCES = ["SALARY TRANSFER", "FREELANCE PAYMENT", "ARUL GUPTA", "REIMBURSEMENT HDFC"]


# ─────────────────────────────────────────────────────────────────────────────
# SMS Parser — Regex patterns for BOI SMS
# ─────────────────────────────────────────────────────────────────────────────

class BOISMSParser:
    """Parses Bank SMS messages to extract transaction data."""

    # Generic amounts: "Rs.500", "INR 500", "Rs 500", "Salary of Rs.500"
    AMOUNT_PATTERN = re.compile(r"(?:Rs\.?|INR)\s*(\d+(?:\.\d+)?)", re.IGNORECASE)
    
    # Merchants after certain keywords
    MERCHANT_PATTERN = re.compile(r"(?:credited to|Info:|UPI:|at|towards SALARY|NEFT-)\s*([^.]+)", re.IGNORECASE)

    # Date patterns
    DATE_PATTERN_DMY_DASH = re.compile(r"(\d{2})-(\d{2})-(\d{2,4})")    # 28-03-26
    DATE_PATTERN_DMONTHY = re.compile(r"(\d{2})(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)(\d{2})", re.IGNORECASE)

    MONTH_MAP = {
        "jan": 1, "feb": 2, "mar": 3, "apr": 4, "may": 5, "jun": 6,
        "jul": 7, "aug": 8, "sep": 9, "oct": 10, "nov": 11, "dec": 12
    }

    def parse(self, sms: str) -> Optional[Dict]:
        """Parse an SMS and return transaction dict or None."""
        transaction_type = None
        amount = None
        merchant = "Unknown"
        date = datetime.now().strftime("%Y-%m-%d")
        payment_method = "UPI"

        sms_lower = sms.lower()
        
        # Determine type
        is_debit = any(w in sms_lower for w in ["debited", "spent"])
        is_credit = any(w in sms_lower for w in ["credited", "salary of"])
        
        if is_debit:
            transaction_type = "EXPENSE"
        elif is_credit:
            transaction_type = "INCOME"
        else:
            return None

        if "credit card" in sms_lower:
            payment_method = "CREDIT_CARD"
        elif "neft" in sms_lower or "salary" in sms_lower:
            payment_method = "BANK_TRANSFER"

        amt_match = self.AMOUNT_PATTERN.search(sms)
        if amt_match:
            amount = float(amt_match.group(1))
            
        merch_match = self.MERCHANT_PATTERN.search(sms)
        if merch_match:
            # clean up merchant string
            m = merch_match.group(1).strip()
            m = re.sub(r"via\s+UPI.*|on\s+\d+.*", "", m, flags=re.IGNORECASE).strip()
            if len(m) > 1:
                merchant = m.title()
                
        if transaction_type == "INCOME" and "salary" in sms_lower:
            merchant = "Salary / Employer"

        # Parse date
        d_match = self.DATE_PATTERN_DMY_DASH.search(sms)
        if d_match:
            day, month, year = d_match.groups()
            year_full = int(year) + 2000 if len(year) == 2 else int(year)
            date = f"{year_full:04d}-{int(month):02d}-{int(day):02d}"
        else:
            d_match2 = self.DATE_PATTERN_DMONTHY.search(sms)
            if d_match2:
                day, mon_str, year = d_match2.groups()
                month_num = self.MONTH_MAP.get(mon_str.lower(), 1)
                year_full = int(year) + 2000
                date = f"{year_full:04d}-{month_num:02d}-{int(day):02d}"

        if amount is None or transaction_type is None:
            return None

        category = self._categorize(merchant, transaction_type)

        return {
            "description": merchant,
            "amount": round(amount, 2),
            "date": date,
            "category": category,
            "type": transaction_type,
            "paymentMethod": payment_method
        }

    def _categorize(self, merchant: str, txn_type: str) -> str:
        if txn_type == "INCOME":
            return "Income"
        merchant_upper = merchant.upper()
        if any(k in merchant_upper for k in ["SWIGGY", "ZOMATO", "ZEPTO", "BLINKIT", "DOMINO", "KFC", "FOOD"]):
            return "Food"
        if any(k in merchant_upper for k in ["OLA", "UBER", "RAPIDO", "IRCTC", "IXIGO", "BUS", "TRAIN"]):
            return "Transport"
        if any(k in merchant_upper for k in ["AMAZON", "FLIPKART", "MYNTRA", "MEESHO", "SHOP"]):
            return "Shopping"
        if any(k in merchant_upper for k in ["NETFLIX", "HOTSTAR", "SPOTIFY", "BOOKMYSHOW"]):
            return "Entertainment"
        if any(k in merchant_upper for k in ["TATA POWER", "GAS", "AIRTEL", "JIO", "ELECTRIC"]):
            return "Utilities"
        if any(k in merchant_upper for k in ["APOLLO", "PRACTO", "PHARMEASY", "NETMEDS", "HOSPITAL"]):
            return "Healthcare"
        if any(k in merchant_upper for k in ["UNACADEMY", "BYJU", "UDEMY", "COURSERA"]):
            return "Education"
        return "Others"


# ─────────────────────────────────────────────────────────────────────────────
# SMS Generator — creates synthetic BOI-style SMS
# ─────────────────────────────────────────────────────────────────────────────

class BOISMSGenerator:
    def __init__(self, account_no: str = "XX6208"):
        self.account_no = account_no
        self.balance = random.uniform(2000, 50000)

    def generate_debit_sms(self, amount: float, merchant: str, date_str: str) -> str:
        ref = random.randint(100000000000, 999999999999)
        self.balance = max(0, self.balance - amount)
        template = random.choice(DEBIT_TEMPLATES)
        d = datetime.strptime(date_str, "%Y-%m-%d")
        date_fmt = f"{d.day:02d}{d.strftime('%b')}{str(d.year)[2:]}"
        return template.format(
            amount=f"{amount:.2f}", merchant=merchant,
            ref=ref, date=date_fmt, bal=f"{self.balance:.2f}"
        )

    def generate_credit_sms(self, amount: float, sender: str, date_str: str) -> str:
        ref = random.randint(100000000000, 999999999999)
        self.balance += amount
        template = random.choice(CREDIT_TEMPLATES)
        d = datetime.strptime(date_str, "%Y-%m-%d")
        date_fmt = f"{d.day:02d}-{d.month:02d}-{str(d.year)[2:]}"
        return template.format(
            amount=f"{amount:.2f}", merchant=sender,
            ref=ref, date=date_fmt, bal=f"{self.balance:.2f}"
        )

    def generate_random_sms(self, date_str: str) -> Tuple[str, str]:
        """Returns (sms_text, transaction_type)"""
        is_income = random.random() < 0.25  # 25% income transactions
        if is_income:
            amount = round(random.uniform(500, 15000), 2)
            sender = random.choice(INCOME_SOURCES)
            return self.generate_credit_sms(amount, sender, date_str), "INCOME"
        else:
            category = random.choice(list(MERCHANTS.keys()))
            merchant = random.choice(MERCHANTS[category])
            amount = round(random.uniform(50, 2000), 2)
            return self.generate_debit_sms(amount, merchant, date_str), "EXPENSE"


# ─────────────────────────────────────────────────────────────────────────────
# Finance Tracker API Client
# ─────────────────────────────────────────────────────────────────────────────

class FinanceTrackerClient:
    def __init__(self, base_url: str = "http://localhost:8080"):
        self.base_url = base_url
        self.session = requests.Session()
        self.session.headers.update({'Content-Type': 'application/json', 'Accept': 'application/json'})
        self.parser = BOISMSParser()
        self.generator = BOISMSGenerator()

    def check_health(self) -> bool:
        try:
            r = self.session.get(f"{self.base_url}/api/health", timeout=5)
            if r.status_code == 200:
                logging.info("[OK] Server is healthy")
                return True
            logging.warning(f"[WARN] Server status: {r.status_code}")
            return False
        except requests.RequestException as e:
            logging.error(f"[ERROR] Health check failed: {e}")
            return False

    def send_transaction(self, payload: Dict) -> bool:
        try:
            r = self.session.post(f"{self.base_url}/api/transactions", json=payload, timeout=10)
            if r.status_code == 200:
                t = r.json()
                logging.info(f"[POST] {t.get('type')} | {t.get('category')} | Rs.{t.get('amount')} | {t.get('description')}")
                return True
            logging.error(f"[ERROR] POST failed: {r.status_code} - {r.text}")
            return False
        except requests.RequestException as e:
            logging.error(f"[ERROR] POST exception: {e}")
            return False

    def process_sms(self, sms: str) -> bool:
        """Parse an SMS and send the transaction to the API."""
        parsed = self.parser.parse(sms)
        if parsed:
            logging.info(f"[SMS] Parsed: {parsed['type']} Rs.{parsed['amount']} - {parsed['description']}")
            return self.send_transaction(parsed)
        else:
            logging.warning(f"[SMS] Could not parse: {sms[:80]}...")
            return False

    def process_real_sms_samples(self):
        """Parse and send the real BOI SMS samples."""
        logging.info(f"[SMS] Processing {len(REAL_BOI_SMS_SAMPLES)} real BOI SMS samples...")
        success = 0
        for sms in REAL_BOI_SMS_SAMPLES:
            if self.process_sms(sms):
                success += 1
            time.sleep(0.2)
        logging.info(f"[SMS] Done: {success}/{len(REAL_BOI_SMS_SAMPLES)} sent successfully")

    def seed_transactions(self, days: int = 30, per_day: int = 3):
        """Generate and send synthetic transactions for the past N days."""
        logging.info(f"[SEED] Generating {days} days × ~{per_day} transactions...")
        total = 0
        for day_offset in range(days, 0, -1):
            date = (datetime.now() - timedelta(days=day_offset)).strftime("%Y-%m-%d")
            count = random.randint(1, per_day)
            for _ in range(count):
                sms, _ = self.generator.generate_random_sms(date)
                parsed = self.parser.parse(sms)
                if parsed and self.send_transaction(parsed):
                    total += 1
                time.sleep(0.05)
        logging.info(f"[SEED] Done: {total} transactions seeded")

    def fetch_analytics_summary(self):
        """Fetch and print analytics summary."""
        try:
            r = self.session.get(f"{self.base_url}/api/analytics", timeout=10)
            if r.status_code == 200:
                d = r.json()
                logging.info(
                    f"[ANALYTICS] Income: Rs.{d.get('totalIncome', 0):.2f} | "
                    f"Expense: Rs.{d.get('totalExpense', 0):.2f} | "
                    f"Net: Rs.{d.get('netBalance', 0):.2f} | "
                    f"Transactions: {d.get('totalTransactions', 0)}"
                )
                return d
        except requests.RequestException as e:
            logging.warning(f"[WARN] Analytics fetch failed: {e}")
        return None

    def simulate_sms_loop(self, interval: int = 30):
        """Continuously generate and send random SMS-parsed transactions."""
        logging.info(f"[SIM] Starting SMS simulation loop (every {interval}s)...")
        while True:
            try:
                if not self.check_health():
                    time.sleep(interval)
                    continue
                date_str = datetime.now().strftime("%Y-%m-%d")
                sms, _ = self.generator.generate_random_sms(date_str)
                logging.info(f"[SMS] Generated: {sms[:100]}")
                self.process_sms(sms)
                self.fetch_analytics_summary()
                time.sleep(interval)
            except KeyboardInterrupt:
                logging.info("[STOP] Simulation stopped")
                break
            except Exception as e:
                logging.error(f"[ERROR] Loop error: {e}")
                time.sleep(interval)


# ─────────────────────────────────────────────────────────────────────────────
# CLI Entry Point
# ─────────────────────────────────────────────────────────────────────────────

def main():
    import argparse
    parser = argparse.ArgumentParser(description='Personal Finance Tracker - SMS Simulator')
    parser.add_argument('--url', default='http://localhost:8080', help='Backend URL')
    parser.add_argument('--interval', type=int, default=30, help='Simulation interval in seconds')
    parser.add_argument('--once', action='store_true', help='Run once and exit')
    parser.add_argument('--simulate-sms', action='store_true', help='Run continuous SMS simulation')
    parser.add_argument('--seed', action='store_true', help='Seed historical transaction data')
    parser.add_argument('--count', type=int, default=30, help='Days of data to seed (default: 30)')
    parser.add_argument('--real-sms', action='store_true', help='Process the real BOI SMS samples')
    args = parser.parse_args()

    client = FinanceTrackerClient(args.url)

    if not client.check_health():
        logging.error("Backend is not running. Start it with: mvnw.cmd spring-boot:run")
        sys.exit(1)

    if args.real_sms:
        client.process_real_sms_samples()
        client.fetch_analytics_summary()
    elif args.seed:
        client.seed_transactions(days=args.count, per_day=4)
        client.fetch_analytics_summary()
    elif args.simulate_sms:
        client.simulate_sms_loop(args.interval)
    elif args.once:
        client.fetch_analytics_summary()
    else:
        # Default: seed real SMS samples then start simulation
        logging.info("[START] Processing real SMS samples first...")
        client.process_real_sms_samples()
        logging.info("[START] Starting continuous simulation...")
        client.simulate_sms_loop(args.interval)


if __name__ == "__main__":
    main()
