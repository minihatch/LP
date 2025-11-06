import java.io.*;
import java.util.*;

public class pass1 {
    static int address = 0;
    static int sadd[] = new int[100];   // symbol addresses
    static int ladd[] = new int[100];   // label addresses

    public static void main(String args[]) {
        BufferedReader br;

        String IS[] = {"ADD", "SUB", "MUL", "MOV"};
        String UserReg[] = {"AREG", "BREG", "CREG", "DREG"};
        String AD[] = {"START", "END"};
        String DL[] = {"DC", "DS"};

        int lc = 0;
        int scount = 0, lcount = 0;
        int k = 0;

        // use dynamic lists for symbols and labels (avoids nulls)
        ArrayList<String> sv = new ArrayList<>(); // symbol names
        ArrayList<String> lv = new ArrayList<>(); // literal names

        try (BufferedReader reader = new BufferedReader(new FileReader("input1.txt"));
             PrintWriter p = new PrintWriter(new File("IM.txt"));
             PrintWriter p1 = new PrintWriter(new File("ST.txt"));
             PrintWriter p2 = new PrintWriter(new File("LT.txt"))) {

            String input;
            while ((input = reader.readLine()) != null) {
                // split by whitespace rather than StringTokenizer for simpler logic
                StringTokenizer st = new StringTokenizer(input, " ");
                while (st.hasMoreTokens()) {
                    String tt = st.nextToken();
                    // reset token-level flags
                    boolean regMatched = false;

                    // numeric token (location counter value). Use + to match one or more digits
                    if (tt.matches("\\d+")) {
                        lc = Integer.parseInt(tt);
                        // In original code you printed the LC alone; keep that behaviour
                        p.println(lc);
                        address = lc - 1; // original code did address = lc-1
                        continue; // move to next token (we handled this token)
                    }

                    // Assembler Directives (AD)
                    for (int i = 0; i < AD.length; i++) {
                        if (tt.equals(AD[i])) {
                            p.print("AD " + (i + 1) + " ");
                        }
                    }

                    // Imperative Statements (IS)
                    for (int i = 0; i < IS.length; i++) {
                        if (tt.equals(IS[i])) {
                            p.print("IS " + (i + 1) + " ");
                        }
                    }

                    // User Registers
                    for (int i = 0; i < UserReg.length; i++) {
                        if (tt.equals(UserReg[i])) {
                            p.print((i + 1) + " ");
                            regMatched = true;
                        }
                    }

                    // Declarative statements (DL)
                    for (int i = 0; i < DL.length; i++) {
                        if (tt.equals(DL[i])) {
                            p.print("DL " + (i + 1) + " ");
                        }
                    }

                    // Single-character token at end-of-line and previous token was a register
                    if (tt.length() == 1 && !st.hasMoreTokens() && regMatched) {
                        // symbol reference: check if symbol already exists
                        if (sv.contains(tt)) {
                            int idx = sv.indexOf(tt);
                            p.print("S" + idx);
                        } else {
                            p.print("S" + scount);
                            sv.add(tt);
                            // store the address for this symbol - the address where it was referenced
                            sadd[scount] = address;
                            scount++;
                        }
                    }

                    // Single-character token followed by more tokens (likely symbol with address to be resolved)
                    if (tt.length() == 1 && st.hasMoreTokens()) {
                        p.print(tt + " ");
                        // store reference address for later symbol table generation
                        sadd[k] = address;
                        k++;
                    }

                    // Literal starting with '='
                    if (tt.charAt(0) == '=') {
                        p.print("L" + lcount + " ");
                        lv.add(tt);
                        lcount++;
                    }

                    // If token is DS then the next token gives size
                    if (tt.equals("DS")) {
                        if (st.hasMoreTokens()) {
                            String next = st.nextToken();
                            try {
                                int a = Integer.parseInt(next);
                                // DS reserves 'a' words, so update address accordingly
                                address = address + a - 1; // original logic
                                p.println(); // newline in intermediate file as original code did
                            } catch (NumberFormatException nfe) {
                                System.err.println("Invalid number after DS: " + next);
                            }
                        }
                    }

                    // End of source line -> print newline in IM file
                    if (!st.hasMoreTokens()) {
                        p.println();
                    }
                } // end tokens for this line

                // At end of processing a source line, increment address (as original code did)
                address++;
            } // end file read

            // after reading all lines, adjust address and assign addresses to literals
            address--;
            for (int i = 0; i < lcount; i++) {
                ladd[i] = address;
                address++;
            }

            // write symbol table
            for (int i = 0; i < sv.size(); i++) {
                p1.println(i + "\t" + sv.get(i) + "\t" + sadd[i]);
            }

            // write literal table
            for (int i = 0; i < lv.size(); i++) {
                p2.println(i + "\t" + lv.get(i) + "\t" + ladd[i]);
            }

            // flush and close handled by try-with-resources
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
