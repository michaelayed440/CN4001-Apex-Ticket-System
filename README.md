# Apex Auto Repair & Service Center – Vehicle Service & Repair Ticket Management System

CN4001 Software Development – Course Project – **Milestone 2 (working code)**

Team: Michael Ayed (25103945), Mohamed Soliman (25102625), Adam Alsisi (25104011),
Abdelrahman Mohamed (25100396), Mohamed Mehisen (25102798)

## How to run

Requires Java 11 or newer. From this folder:

```
javac -d out src/*.java
java -cp out Main
```

(In an IDE: create a project, add the files in `src/`, and run `Main`.)

The program saves its data in a `data/` folder next to where you run it.

**First start:** there are no default passwords. The program asks you to create the
Workshop Manager account. The manager then creates the mechanic and customer accounts
(User Management → Create a user). Each new user must choose their own password at the first login.

## Users and what they can do (Milestone 1, slide 5 – plus the customer)

| User | Can do |
|---|---|
| **Workshop Manager** (admin) | Add/edit spare parts stock and prices, edit labour rates, view daily money logs, create users, reset passwords / unlock accounts, search vehicle history, view active tickets, view the audit log |
| **Mechanic / Front Desk** (standard) | Create repair tickets, update ticket status (Waiting / In progress / Ready to pick up), search vehicle history, view active tickets and spare parts (read-only) |
| **Customer** (new) | View the status and service history of **their own** vehicle(s) only. The manager links the account to the customer's license plate(s) |

## Main menu features (slide 6) and validation rules

| Feature | Inputs | Validation |
|---|---|---|
| Ticket Management | license plate, customer name, phone, address, service type, problem description | Plate: letters and numbers only (2–10). Name, phone (7–15 digits), address and text have length and character rules |
| Inventory Control | part name, quantity in stock, price per unit | Quantity and price **cannot be negative**; names unique; sensible maximums |
| Status Update | ticket ID, new status | Ticket ID **must exist** and be active; status chosen from a fixed list |

When a ticket is set to *Ready to pick up*, the mechanic enters the hours worked and the parts used.
The price is calculated from the manager's labour rates and parts prices (staff cannot type a price),
stock is reduced, and the payment is written to the daily money log.

## Course topics (Step 2) – where to find them

| Topic | Where |
|---|---|
| Variables and data types | Throughout (`int`, `double`, `String`, `boolean`, `long`; `ArrayList`) |
| Keyboard input (Scanner) | `InputHelper.java` |
| Input validation | `InputHelper.java` (loops until the answer is valid), `Security.passwordProblem` |
| Selection (if/else, switch) | Menus in `Main.java`, status choice in `TicketService.updateStatus` |
| Loops | Menus, input retry loops, ticket and parts lists |
| Methods | Every class – one small method per task |
| Recursion | `TicketService.binarySearch` (find a ticket by ID) and `AdminService.sumAmounts` (daily revenue total) |
| Secure login | `AuthService.login`, `Security.java` |
| Safe error messages | Login says only "wrong username or password, or the account is locked"; unexpected errors show a short message and the technical detail goes to `data/errors.log` |

## Security (slide 5 lockout rule and slide 7 risks)

- **Lockout:** 3 wrong passwords lock the terminal (the program closes) and the targeted account stays
  locked for 15 minutes, even after a restart. The manager can unlock it at once by resetting the password.
- **Passwords** are never stored: only a random salt and a PBKDF2-SHA256 hash. Hashes are compared in constant time.
- **Password policy:** 8–64 characters, upper + lower case + number, must not contain the username.
- **Same message and timing** for a wrong username and a wrong password.
- **Role-based access:** each role only sees its own menu. Revenue and the money log are manager-only; customer
  addresses are manager-only; customers never see other people's data.
- **Staff cannot tamper with pricing or revenue:** prices come only from the manager's settings, completed
  tickets cannot be edited, and every sensitive action is written to `data/audit.log` (who, what, when – no passwords).
- **No loss of data:** everything is saved to disk after each change, written safely (temporary file, then swapped in).
- **Safe data files:** characters such as `|` and line breaks are rejected, so typed text cannot damage the files;
  damaged records are skipped instead of crashing the program.
- `.gitignore` keeps the `data/` folder (hashes, phone numbers, addresses, revenue) out of GitHub.

## Notes

- Currency symbol: change `CURRENCY` in `Ui.java`.
- If the program is run inside an IDE that has no console, the password cannot be hidden while typing.
  In a normal terminal it is hidden.
- Milestone 3 is not included yet.
