This project implements an in-memory Digital Wallet System in Java, supporting wallet creation, money transfers, transaction statements, account overview, and customer reward offers.
The system uses a custom currency called FkRupee (F₹) with a minimum transferable amount of F₹ 0.0001.

🚀 Features
1. Wallet Operations

CreateWallet <accountHolder> <amount>

Creates a new wallet for the user with an initial balance.

Balance cannot be negative.

TransferMoney <from> <to> <amount>

Transfers money between two wallets.

Ensures sufficient balance and valid transfer amount.

Statement <accountHolder>

Displays all transactions (credit/debit/offers) for a wallet.

Overview

Displays the current balance of all wallets.

Offers
🔹 Offer 1: Balance Match Reward

When Customer A transfers money to Customer B and both have the same balance after the transaction,
👉 Both customers receive F₹ 10 as a reward.

🔹 Offer 2: Top Transaction Reward

Triggered using the command Offer2.

The top 3 customers (by number of transactions) receive:

🥇 F₹ 10

🥈 F₹ 5

🥉 F₹ 2

Tie-breaking rules:

1.Higher number of transactions

2.Higher account balance

3.Earlier account creation time

💰 Bonus Feature: Fixed Deposit (FD)

FixedDeposit <accountHolder> <fd_amount>

Parks the FD amount for the user.

If the balance remains above fd_amount for the next 5 transactions,
👉 User earns F₹ 10 as interest.

If balance drops below fd_amount:

FD is dissolved.

User must create a new FD again.

