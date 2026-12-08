# Vehicle Service & Repair Ticket Management System

**Apex Auto Repair & Service Center** – CN4001 Software Development, Milestone 3

A console-based Java program that replaces paper repair slips with stored tickets, spare-parts stock, labour billing and vehicle history, with access that depends on each person's role.

## Team

| Name | ID |
|---|---|
| Michael Ayed | 25103945 |
| Mohamed Soliman | 25102625 |
| Adam Alsisi | 25104011 |
| Abdelrahman Mohamed | 25100396 |
| Mohamed Mehisen | 25102798 |

## The Problem and Solution

**Problem:** Repair notes and parts lists on paper slips get lost or greasy, which leads to phone calls, messy data and invoicing mistakes.

**Solution:** One program that stores tickets, parts and repair history. Paperwork is never lost, charges are clear, and customers call less.

## Requirements

- Java 11 or newer (JDK)
- A terminal. Passwords are hidden when run in a real terminal; some IDE consoles cannot hide them.

## How to Run

Put all `.java` files in one folder, then:

```
javac *.java
java Main
```

On the very first start there are no accounts, so the program asks you to create the **Workshop Manager** account. There are no default passwords in the code.

All data is saved in a `data/` folder next to the program after every change.

## Users and Menus

| Role | Can do |
|---|---|
| **Workshop Manager** | Spare parts stock, labour rates, daily money logs, create accounts and reset passwords, audit log, search vehicle history, view active tickets |
| **Mechanic / Front Desk** | Create tickets, update ticket status, search vehicle history, view active tickets and spare parts |
| **Customer** | See own vehicle status, see own service history, change own password |

Every role sees only the menu it needs. Customers are linked to their vehicles by license plate and only see tickets for those plates.

## How a Ticket Works

1. **Create** – plate, customer details, service type and problem description are saved as a ticket (IDs start at 1001).
2. **Waiting** – every new ticket starts here.
3. **In progress** – the status is updated while the work is done.
4. **Ready to pick up** – labour hours and parts used are entered, the total is billed, stock goes down and the payment is added to the daily money log. This cannot be undone.

Prices are never typed by staff: labour comes from the manager's hourly rates and parts from the stock list.

Default hourly labour rates (changeable by the manager): Regular servicing $35, Mechanical repair $55, Diagnosis $45, Parts replacement $40, Other $40.

Parts with 3 or fewer left are flagged as low stock, and 0 as out of stock.

## Program Parts

| Part of the program | Files | What it does |
|---|---|---|
| Menus, input and data saving | `Main.java`, `InputHelper.java`, `DataStore.java` | Role menus, validated Scanner input, saving to files, safe error messages |
| Secure login and accounts | `Security.java`, `AuthService.java`, `User.java` | Password hashing, 3-attempt lockout, password rules |
| Ticket management | `Ticket.java`, `TicketService.java` | Creating tickets, status changes, billing, recursive binary search by ticket ID |
| Inventory control | `Part.java`, `InventoryService.java`, `Ui.java` | Adding parts, stock and price changes, no negative values, display helpers |
| Manager tools | `AdminService.java`, `MoneyEntry.java` | Labour rates, daily money logs (recursive revenue total), user management, audit log |

## Security and Privacy

- **Safe passwords:** salted PBKDF2 hashing. Passwords are never stored as plain text.
- **Strong rules:** 8 to 64 characters with an uppercase letter, a lowercase letter and a number, and not containing the username.
- **Lockout:** 3 wrong passwords lock the terminal (the program closes). The attacked account stays locked for 15 minutes, even after a restart, or until the manager resets its password.
- **First login:** temporary passwords set by the manager must be changed straight away.
- **Private data:** customers never see phone numbers or addresses. Only the manager sees addresses and revenue.
- **Audit log:** logins, ticket updates and every price, stock or rate change are recorded. The manager can view the last 20 entries.
- **Safe input and data:** every input is validated, and characters such as `|` and line breaks are rejected so the data files cannot be damaged. Files are written to a temporary file and then swapped in, so a crash never leaves a half-written file.

## Data Files (in `data/`)

| File | Contents |
|---|---|
| `users.txt` | Accounts (salt and hash only, no passwords) |
| `tickets.txt` | All repair tickets |
| `parts.txt` | Spare parts stock and prices |
| `money_log.txt` | Payments recorded when tickets are completed |
| `labour_rates.txt` | Hourly rate per service type |
| `audit.log` | Who did what and when |
| `errors.log` | Technical error details for developers |

To reset the system, close the program and delete the `data/` folder.
