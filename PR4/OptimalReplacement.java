import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
//import java.util.*;

public class OptimalReplacement {
    public static void main(String[] args) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(System.in));

        int frames, pointer = 0, hit = 0, fault = 0, ref_len;
        boolean isFull = false;
        int[] buffer;
        int[] reference;
        int[][] mem_layout;

        System.out.print("Please enter the number of Frames: ");
        frames = Integer.parseInt(br.readLine());

        System.out.print("Please enter the length of the Reference string: ");
        ref_len = Integer.parseInt(br.readLine());

        reference = new int[ref_len];
        mem_layout = new int[ref_len][frames];
        buffer = new int[frames];

        for (int j = 0; j < frames; j++)
            buffer[j] = -1;

        System.out.println("Please enter the reference string: ");
        for (int i = 0; i < ref_len; i++) {
            reference[i] = Integer.parseInt(br.readLine());
        }

        System.out.println();

        for (int i = 0; i < ref_len; i++) {
            int search = -1;

            // Check if page is already in frame (HIT)
            for (int j = 0; j < frames; j++) {
                if (buffer[j] == reference[i]) {
                    search = j;
                    hit++;
                    break;
                }
            }

            // If not found (FAULT)
            if (search == -1) {
                if (isFull) {
                    int[] index = new int[frames];
                    boolean[] index_flag = new boolean[frames];

                    // Find future uses of each page
                    for (int j = i + 1; j < ref_len; j++) {
                        for (int k = 0; k < frames; k++) {
                            if ((reference[j] == buffer[k]) && (!index_flag[k])) {
                                index[k] = j;
                                index_flag[k] = true;
                                break;
                            }
                        }
                    }

                    int max = index[0];
                    pointer = 0;

                    if (max == 0)
                        max = 200;

                    // Find the page not used for longest in future
                    for (int j = 0; j < frames; j++) {
                        if (index[j] == 0)
                            index[j] = 200; // not found again → replace this one
                        if (index[j] > max) {
                            max = index[j];
                            pointer = j;
                        }
                    }
                }

                buffer[pointer] = reference[i];
                fault++;

                if (!isFull) {
                    pointer++;
                    if (pointer == frames) {
                        pointer = 0;
                        isFull = true;
                    }
                }
            }

            // Copy current buffer to memory layout
            for (int j = 0; j < frames; j++)
                mem_layout[i][j] = buffer[j];
        }

        // Display memory layout
        System.out.println("\nMemory Layout:");
        for (int i = 0; i < frames; i++) {
            for (int j = 0; j < ref_len; j++)
                System.out.printf("%3d ", mem_layout[j][i]);
            System.out.println();
        }

        System.out.println("\nThe number of Hits: " + hit);
        System.out.println("Hit Ratio: " + (float) hit / ref_len);
        System.out.println("The number of Faults: " + fault);
    }
}
