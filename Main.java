import java.util.Scanner;

// User class holds username, id, role, and password
class User {
    String n;
    String i;
    String r;
    String p;

    User(String n, String i, String r, String p) {
        this.n = n;
        this.i = i;
        this.r = r.toLowerCase();
        this.p = p;
    }
}

// Implements Least Privilege by assigning permissions based on role
class PM {
    String getP(User u) {
        switch (u.r) {
            case "student":
                return "VIEW ONLY";
            case "teacher":
                return "VIEW + EDIT";
            case "admin":
                return "FULL ACCESS";
            default:
                return "NO ACCESS";
        }
    }
}

// Implements Defense in Depth by adding multiple security layers
class SL {
    // Password check
    boolean checkP(User u, String p) {
        return u.p.equals(p);
    }

    // 2FA check (fixed code for simplicity)
    boolean check2FA(String c) {
        return c.equals("123456");
    }

    // Blocks suspicious actions
    boolean blockBad(String a) {
        String al = a.toLowerCase();
        if (al.contains("delete") || al.contains("drop") || al.contains("hack")) {
            System.out.println("Blocked suspicious action!");
            return false;
        }
        return true;
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner s = new Scanner(System.in);

        // Predefined user accounts
        User stu = new User("Tatsumi", "1425", "student", "1234");
        User tea = new User("Keiko", "2847", "teacher", "1234");
        User adm = new User("Hiroshi", "3918", "admin", "1234");

        PM pm = new PM();
        SL sl = new SL();

        while (true) {
            System.out.println("Select account to login:");
            System.out.println("1. Student");
            System.out.println("2. Teacher");
            System.out.println("3. Admin");
            System.out.print("Enter choice (1-3): ");

            String ch = s.nextLine();
            User cu = null;
            switch (ch) {
                case "1":
                    cu = stu;
                    break;
                case "2":
                    cu = tea;
                    break;
                case "3":
                    cu = adm;
                    break;
                default:
                    System.out.println("Invalid choice. Exiting.");
                    s.close();
                    return;
            }

            System.out.println("Logging in as " + cu.n + " (" + cu.r + "), ID: " + cu.i);

            // Password retry loop
            boolean pOk = false;
            while (!pOk) {
                System.out.print("Enter password: ");
                String p = s.nextLine();
                pOk = sl.checkP(cu, p);
                if (!pOk) {
                    System.out.println("Wrong password.");
                    if (!askR(s)) {
                        System.out.println("Exiting program. Bye!");
                        s.close();
                        return;
                    }
                }
            }

            // 2FA retry loop
            boolean tOk = false;
            while (!tOk) {
                System.out.print("Enter 2FA code (hint: 123456): ");
                String c = s.nextLine();
                tOk = sl.check2FA(c);
                if (!tOk) {
                    System.out.println("2FA failed.");
                    if (!askR(s)) {
                        System.out.println("Exiting program. Bye!");
                        s.close();
                        return;
                    }
                }
            }

            System.out.println("Login successful!");
            String per = pm.getP(cu);
            System.out.println("Your permission level: " + per);

            if ("student".equals(cu.r)) {
                // For students: single action, then exit if successful, else loop back to login
                printUT();
                System.out.print("Enter action (" + per + ") to perform: ");
                String a = s.nextLine();
                if (!sl.blockBad(a)) {
                    System.out.println("Action blocked by security system.");
                    continue; // Loop back to login
                }
                if (a.toLowerCase().contains("view")) {
                    System.out.println("Action performed successfully.");
                    s.close();
                    return; // Exit after successful action for student
                } else {
                    System.out.println("You do NOT have permission to perform this action. Looping back to login.");
                    continue; // Loop back to login
                }
            } else {
                // For teachers and admins: loop for multiple actions
                while (true) {
                    printUT();
                    System.out.print("Enter action (" + per + ") to perform: ");
                    String a = s.nextLine();
                    if (!sl.blockBad(a)) {
                        System.out.println("Action blocked by security system.");
                        continue; // Continue action loop
                    }
                    boolean allowed = false;
                    if ("FULL ACCESS".equals(per)) {
                        allowed = true;
                    } else if ("VIEW + EDIT".equals(per)) {
                        if (a.toLowerCase().contains("view") || a.toLowerCase().contains("edit")) {
                            allowed = true;
                        }
                    }
                    if (allowed) {
                        System.out.println("Action performed successfully.");
                        // Continue the action loop for teachers/admins
                    } else {
                        System.out.println("You do NOT have permission to perform this action.");
                        // Continue the action loop
                    }
                }
            }
        }
    }

    // Helper method for retry prompts
    private static boolean askR(Scanner s) {
        while (true) {
            System.out.print("Would you like to try again? (y/n): ");
            String i = s.nextLine().trim().toLowerCase();
            if ("y".equals(i)) {
                return true;
            } else if ("n".equals(i)) {
                return false;
            } else {
                System.out.println("Please enter 'y' or 'n'.");
            }
        }
    }

    // Prints a fixed table of users (Name and ID)
    private static void printUT() {
        System.out.println("\nUser Table:");
        System.out.println("----------------");
        System.out.printf("%-10s | %-4s\n", "Name", "ID");
        System.out.println("----------------");
        System.out.printf("%-10s | %-4s\n", "Tatsumi", "1425");
        System.out.printf("%-10s | %-4s\n", "Keiko", "2847");
        System.out.printf("%-10s | %-4s\n", "Hiroshi", "3918");
        System.out.println();
    }
          }
