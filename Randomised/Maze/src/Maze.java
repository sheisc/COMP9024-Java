import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

public class Maze {

    static final int ROWS = 10;
    static final int COLS = 10;

    // The state of a position in the maze:
    //      NOT_VISITED -> TO_RIGHT -> TO_DOWN -> TO_LEFT -> TO_UP -> FINISHED
    //
    // (C: typedef enum {...} PositionState;  int constants are used in Java,
    //  as the states are combined with bitwise operators.)

    // This position has not been visited yet
    static final int NOT_VISITED = 0;
    // go to visit the adjacent rightward position
    static final int TO_RIGHT = 1;
    // go to visit the adjacent downward position
    static final int TO_DOWN = 2;
    // go to visit the adjacent leftward position
    static final int TO_LEFT = 4;
    // go to visit the adjacent upward position
    static final int TO_UP = 8;
    // We have explored all four directions of the current position, 
    static final int FINISHED = 0x0F;

    // Command line

    // see https://en.wikipedia.org/wiki/Arrows_(Unicode_block)
    private static final String rightArrowUnicodeStr = "\u2192";
    private static final String downArrowUnicodeStr = "\u2193";
    private static final String leftArrowUnicodeStr = "\u2190";
    private static final String upArrowUnicodeStr = "\u2191";

    // https://www.fileformat.info/info/unicode/char/1f5fc/index.htm
    private static final String towerUnicodeStr = new String(Character.toChars(0x1F5FC));

    // Html
    // see https://en.wikipedia.org/wiki/Arrows_(Unicode_block)
    private static final String rightArrowHtml = "&#x2192;";
    private static final String downArrowHtml = "&#x2193;";
    private static final String leftArrowHtml = "&#x2190;";
    private static final String upArrowHtml = "&#x2191;";

    // https://www.fileformat.info/info/unicode/char/1f5fc/index.htm
    private static final String towerHtml = "&#128508;";


    // The information about a position in the maze
    static class PositionInfo {
        // blocked:  1
        // not blocked: 0, 
        int blocked;

        /////////// used when exploring the maze ///////
        // which row
        int r;
        // which col
        int c;
        // the state of the current position
        int state;
        // refers to a unicode string, e.g., upArrowUnicodeStr
        String dirStr;
        String dirStrHtml;
    }

    private static final int[][] map = {
        {1, 1, 1, 1, 0, 1, 1, 1, 1, 1}, 
        {0, 0, 0, 0, 0, 0, 0, 0, 0, 1}, 
        {1, 0, 1, 1, 1, 0, 1, 0, 0, 1}, 
        {1, 0, 1, 0, 0, 0, 1, 0, 0, 1}, 
        {1, 0, 1, 0, 0, 1, 1, 1, 1, 1},
        {1, 0, 1, 1, 1, 0, 0, 0, 0, 0},
        {1, 0, 0, 0, 1, 0, 0, 1, 0, 0},
        {1, 0, 1, 1, 1, 0, 1, 0, 1, 0},
        {1, 0, 0, 0, 0, 0, 1, 1, 1, 0},
        {1, 1, 1, 1, 0, 0, 1, 0, 1, 0},
    };

    private static final PositionInfo[][] maze = new PositionInfo[ROWS][COLS];

    static {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                maze[r][c] = new PositionInfo();
            }
        }
    }

    private static final PositionInfo pStartPos = maze[1][0];

    // For PrintMaze()
    private static int cnt = 0;

    ///////////////////////////// random numbers (C: srandom() and random()) /////////////////////////////
    private static Random rng = new Random(0);

    /*
        Like C's srandom(seed): set the seed for a new sequence of pseudo-random integers.
        main() calls srandom(time(NULL)), i.e., the number of seconds since the Epoch.
        (java.util.Random is a different generator, so the sequence differs from glibc's.)
     */
    public static void srandom(long seed) {
        rng = new Random(seed);
    }

    // Like C's random(): returns a random number in the range from 0 to ((2**31) - 1)
    public static long random() {
        return rng.nextInt() & 0x7FFFFFFFL;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////

    private static void InitMaze() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                maze[r][c].blocked = map[r][c];
                maze[r][c].r = r;
                maze[r][c].c = c;
                maze[r][c].state = NOT_VISITED;
                maze[r][c].dirStr = null;
                maze[r][c].dirStrHtml = null;
            }
        }
        cnt = 0;
    }

    private static boolean IsLegalPosition(int r, int c) {
        return (r >= 0) && (r < ROWS) && (c >= 0) && (c < COLS);
    }

    private static boolean IsExitPosition(int r, int c) {
        if (IsLegalPosition(r, c)) {
            return (r == ROWS - 2) && (c == COLS - 1);
        } else {
            return false;
        }    
    }

    private static long imgCnt = 0;

    private static void PrintMaze(String stepName) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("-------------------------  %s %d ----------------------------\n", stepName, cnt));
        cnt++;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (maze[r][c].blocked != 0) {
                    sb.append("X   ");
                } 
                else if (IsExitPosition(r, c)) {
                    sb.append(String.format("%s   ", towerUnicodeStr));
                }
                else {
                    if (maze[r][c].dirStr != null) {
                        sb.append(String.format("%s   ", maze[r][c].dirStr));
                    } else {
                        sb.append("    ");
                    }
                }
            }
            if (r == ROWS - 1)
                sb.append("\n");
            else
                sb.append("\n\n");
        }
        sb.append("---------------------------------------------------------------\n\n\n");
        System.out.print(sb);
        System.out.flush();
        // generate an image
        MazeGenOneImage("maze", "images/HtmlMaze", imgCnt);
        imgCnt++;
    }

    /*
        If (r, c) is a legal position, it is not blocked and it has not been explored yet,
        then
            push its position information onto the data stack
     */
    private static void PushAdjacentPosition(Stack pStack, int r, int c, int initState) {
        if (IsLegalPosition(r, c)) {
            if (maze[r][c].blocked == 0 && (maze[r][c].state == NOT_VISITED)) {
                PositionInfo pPos = maze[r][c];
                pPos.state = initState;
                Stack.StackPush(pStack, pPos);
            }
        }
    }


    /*
      State transition:

           TO_RIGHT -> TO_DOWN -> TO_LEFT -> TO_UP -> FINISHED
     */
    public static void ExploreMaze() {
        Stack pStack = Stack.CreateStack();
        // Initialize the maze
        InitMaze();

        String stepName = "Step";
        PrintMaze(stepName);
        // Push the start position
        pStartPos.state = TO_RIGHT;
        Stack.StackPush(pStack, pStartPos);

        while (!Stack.StackIsEmpty(pStack)) {
            PositionInfo pCurPos = Stack.StackPeek(pStack);
            if (IsExitPosition(pCurPos.r, pCurPos.c)) {
                break;
            }
            switch (pCurPos.state) {
            case TO_RIGHT:
                pCurPos.dirStr = rightArrowUnicodeStr;
                pCurPos.dirStrHtml = rightArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r, pCurPos.c + 1, TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go downward.
                pCurPos.state = TO_DOWN;
                break;
            case TO_DOWN:
                pCurPos.dirStr = downArrowUnicodeStr;
                pCurPos.dirStrHtml = downArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r + 1, pCurPos.c, TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go leftward.
                pCurPos.state = TO_LEFT;
                break;
            case TO_LEFT:
                pCurPos.dirStr = leftArrowUnicodeStr;
                pCurPos.dirStrHtml = leftArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r, pCurPos.c - 1, TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go upward.
                pCurPos.state = TO_UP;
                break;
            case TO_UP:
                pCurPos.dirStr = upArrowUnicodeStr;
                pCurPos.dirStrHtml = upArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r - 1, pCurPos.c, TO_RIGHT);
                // When this position becomes the top element on the stack,  
                // we have finished all directions.
                pCurPos.state = FINISHED;
                break;
            case FINISHED:
                pCurPos.dirStr = null;
                pCurPos.dirStrHtml = null;
                Stack.StackPop(pStack);
                break;
            default:
                break;
            }
            PrintMaze(stepName);
        }

        Stack.ReleaseStack(pStack);
        PrintMaze(stepName);
    }

/* #if 0   (like the C version, this code is disabled; delete this line and the '#endif' line below to enable it)
    //
    //  This function returns the next unexplored state randomly and also updates pCurPos.state.
    //
    private static int NextUnexploredState(PositionInfo pCurPos) {
        long x;
        long state = pCurPos.state;
        assert pCurPos.state != FINISHED;
        // randomly generate an integer x in {0, 1, 2, 3},
        // such that (1 << x) represents a state which has not been explored yet.
        do {
            x = random();
            x %= 4;
        } while (((1 << x) & state) != 0);

        int nextState = (1 << x);
        pCurPos.state |= nextState;
        return nextState;
    }


    public static void ExploreMazeRandomly() {
        Stack pStack = Stack.CreateStack();
        // Initialize the maze
        InitMaze();
        String stepName = "Random Step";
        PrintMaze(stepName);

        // pStartPos.state = NOT_VISITED;
        Stack.StackPush(pStack, pStartPos);

        while (!Stack.StackIsEmpty(pStack)) {
            PositionInfo pCurPos = Stack.StackPeek(pStack);
            if (IsExitPosition(pCurPos.r, pCurPos.c)) {
                break;
            }        
            int nextState;
            if (pCurPos.state != FINISHED) {
                nextState = ______Q1______;
            } else {
                nextState = FINISHED;
            }
            //      
            switch (nextState) {
            case TO_RIGHT:
                pCurPos.dirStr = rightArrowUnicodeStr;
                pCurPos.dirStrHtml = rightArrowHtml;
                ______Q2______;
                break;
            case TO_DOWN:
                pCurPos.dirStr = downArrowUnicodeStr;
                pCurPos.dirStrHtml = downArrowHtml;
                ______Q3______;
                break;
            case TO_LEFT:
                pCurPos.dirStr = leftArrowUnicodeStr;
                pCurPos.dirStrHtml = leftArrowHtml;
                ______Q4______;
                break;
            case TO_UP:
                pCurPos.dirStr = upArrowUnicodeStr;
                pCurPos.dirStrHtml = upArrowHtml;
                ______Q5______;
                break;
            case FINISHED:
                pCurPos.dirStr = null;
                pCurPos.dirStrHtml = null;
                Stack.StackPop(pStack);
                break;
            default:
                break;
            }
            PrintMaze(stepName);
        }

        Stack.ReleaseStack(pStack);
        PrintMaze(stepName);
    }
#endif */



    ////////////////////////////// Maze2Dot (for visualizing the algorithm) ///////////////////////////////////////

    private static void PrintHtmlTable(PrintWriter dotFile) {
        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");
        for (int r = 0; r < ROWS; r++) {
            dotFile.printf("<tr> \n");
            for (int c = 0; c < COLS; c++) {

                if (maze[r][c].blocked != 0) {
                    // Green block
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\"></td> \n");
                }
                else if (IsExitPosition(r, c)) {
                    dotFile.printf("<td width=\"30\" height=\"30\">%s</td> \n", towerHtml);
                }
                else {
                    PositionInfo pCurPos = maze[r][c];
                    if (pCurPos.dirStrHtml != null) {
                        dotFile.printf("<td width=\"30\" height=\"30\">%s</td> \n", pCurPos.dirStrHtml);
                    } else {
                        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"></td> \n");
                    }
                }
            }
            dotFile.printf("</tr> \n");
        }
        dotFile.printf("</table> \n");
    }

    /*
        Dot Files
     */
    static void Maze2Dot(String filePath,
                         String graphName,
                         boolean displayVisited) {
        try (PrintWriter dotFile = new PrintWriter(
                 Files.newBufferedWriter(Path.of(filePath), StandardCharsets.UTF_8))) {
            dotFile.printf("digraph %s { \n", graphName);
            dotFile.printf("Maze [shape=none, margin=0, label=< \n");

            PrintHtmlTable(dotFile);

            dotFile.printf("  >]; \n");
            dotFile.printf("} \n");
        } catch (IOException e) {
            // like C: silently ignore it if the file cannot be opened
        }
    }

    // Execute the command in a child process (like C's system(), fork() + exec() on Linux)
    static int system(String command) {
        try {
            return new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    public static void MazeGenOneImage(String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Maze2Dot(dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        system(command);
    }
}
