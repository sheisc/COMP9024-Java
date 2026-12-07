import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.util.Random;

/*
    Java port of Maze.c / Maze.h
 */
public class Maze {
    static final int ROWS = 10;
    static final int COLS = 10;

    // The state of a position in the maze:
    //      NOT_VISITED -> TO_RIGHT -> TO_DOWN -> TO_LEFT -> TO_UP -> FINISHED
    // (an enum in C; int constants here, because the states are also used as bit flags)
    static final class PositionState {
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

        private PositionState() {
        }
    }

    // Command line

    // see https://en.wikipedia.org/wiki/Arrows_(Unicode_block)
    static final String rightArrowUnicodeStr = "\u2192";
    static final String downArrowUnicodeStr = "\u2193";
    static final String leftArrowUnicodeStr = "\u2190";
    static final String upArrowUnicodeStr = "\u2191";

    // https://www.fileformat.info/info/unicode/char/1f5fc/index.htm
    static final String towerUnicodeStr = new String(Character.toChars(0x1F5FC));

    // Html
    // see https://en.wikipedia.org/wiki/Arrows_(Unicode_block)
    static final String rightArrowHtml = "&#x2192;";
    static final String downArrowHtml = "&#x2193;";
    static final String leftArrowHtml = "&#x2190;";
    static final String upArrowHtml = "&#x2191;";

    // https://www.fileformat.info/info/unicode/char/1f5fc/index.htm
    static final String towerHtml = "&#128508;";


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
        // the state of the current position (see PositionState)
        int state;
        // refers to a unicode string, e.g., upArrowUnicodeStr
        String dirStr;
        String dirStrHtml;
    }

    static final int[][] map = {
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

    static final PositionInfo[][] maze = new PositionInfo[ROWS][COLS];

    static {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                maze[r][c] = new PositionInfo();
            }
        }
    }

    static final PositionInfo pStartPos = maze[1][0];

    // For PrintMaze()
    static int cnt = 0;

    /*
        Emulation of srandom()/random() in <stdlib.h>.
        random() returns a non-negative pseudo-random number in [0, 2^31 - 1].
     */
    static Random rng = new Random();

    static void srandom(long seed) {
        rng = new Random(seed);
    }

    static long random() {
        return rng.nextInt(Integer.MAX_VALUE);
    }

    static void InitMaze() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                maze[r][c].blocked = map[r][c];
                maze[r][c].r = r;
                maze[r][c].c = c;
                maze[r][c].state = PositionState.NOT_VISITED;
                maze[r][c].dirStr = null;
                maze[r][c].dirStrHtml = null;
            }
        }
        cnt = 0;
    }

    static boolean IsLegalPosition(int r, int c) {
        return (r >= 0) && (r < ROWS) && (c >= 0) && (c < COLS);
    }

    static boolean IsExitPosition(int r, int c) {
        if (IsLegalPosition(r, c)) {
            return (r == ROWS - 2) && (c == COLS - 1);
        } else {
            return false;
        }
    }

    static long imgCnt = 0;

    static void PrintMaze(String stepName) {

        System.out.printf("-------------------------  %s %d ----------------------------\n", stepName, cnt);
        cnt++;

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (maze[r][c].blocked != 0) {
                    System.out.printf("X   ");
                }
                else if (IsExitPosition(r, c)) {
                    System.out.printf("%s   ", towerUnicodeStr);
                }
                else {
                    if (maze[r][c].dirStr != null) {
                        System.out.printf("%s   ", maze[r][c].dirStr);
                    } else {
                        System.out.printf("    ");
                    }
                }
            }
            if (r == ROWS - 1)
                System.out.printf("\n");
            else
                System.out.printf("\n\n");
        }
        System.out.printf("---------------------------------------------------------------\n\n\n");
        // generate an image
        MazeGenOneImage("maze", "images/HtmlMaze", imgCnt);
        imgCnt++;
    }

    /*
        If (r, c) is a legal position, it is not blocked and it has not been explored yet,
        then
            push its position information onto the data stack
     */
    static void PushAdjacentPosition(Stack<PositionInfo> pStack, int r, int c, int initState) {
        if (IsLegalPosition(r, c)) {
            if (maze[r][c].blocked == 0 && (maze[r][c].state == PositionState.NOT_VISITED)) {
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
    static void ExploreMaze() {
        Stack<PositionInfo> pStack = Stack.CreateStack();
        // Initialize the maze
        InitMaze();

        String stepName = "Step";
        PrintMaze(stepName);
        // Push the start position
        pStartPos.state = PositionState.TO_RIGHT;
        Stack.StackPush(pStack, pStartPos);

        while (!Stack.StackIsEmpty(pStack)) {
            PositionInfo pCurPos = Stack.StackPeek(pStack);
            if (IsExitPosition(pCurPos.r, pCurPos.c)) {
                break;
            }
            switch (pCurPos.state) {
            case PositionState.TO_RIGHT:
                pCurPos.dirStr = rightArrowUnicodeStr;
                pCurPos.dirStrHtml = rightArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r, pCurPos.c + 1, PositionState.TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go downward.
                pCurPos.state = PositionState.TO_DOWN;
                break;
            case PositionState.TO_DOWN:
                pCurPos.dirStr = downArrowUnicodeStr;
                pCurPos.dirStrHtml = downArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r + 1, pCurPos.c, PositionState.TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go leftward.
                pCurPos.state = PositionState.TO_LEFT;
                break;
            case PositionState.TO_LEFT:
                pCurPos.dirStr = leftArrowUnicodeStr;
                pCurPos.dirStrHtml = leftArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r, pCurPos.c - 1, PositionState.TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we need to go upward.
                pCurPos.state = PositionState.TO_UP;
                break;
            case PositionState.TO_UP:
                pCurPos.dirStr = upArrowUnicodeStr;
                pCurPos.dirStrHtml = upArrowHtml;
                PushAdjacentPosition(pStack, pCurPos.r - 1, pCurPos.c, PositionState.TO_RIGHT);
                // When this position becomes the top element on the stack,
                // we have finished all directions.
                pCurPos.state = PositionState.FINISHED;
                break;
            case PositionState.FINISHED:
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

// #if 0
/*
    //
    //  This function returns the next unexplored state randomly and also updates pCurPos.state.
    //
    static int NextUnexploredState(PositionInfo pCurPos) {
        long x;
        long state = (long) (pCurPos.state);
        assert pCurPos.state != PositionState.FINISHED;
        // randomly generate an integer x in {0, 1, 2, 3},
        // such that (1 << x) represents a state which has not been explored yet.
        do {
            x = random();
            x %= 4;
        } while (((1 << x) & state) != 0);

        int nextState = 1 << x;
        pCurPos.state |= nextState;
        return nextState;
    }


    static void ExploreMazeRandomly() {
        Stack<PositionInfo> pStack = Stack.CreateStack();
        // Initialize the maze
        InitMaze();
        String stepName = "Random Step";
        PrintMaze(stepName);

        // pStartPos.state = PositionState.NOT_VISITED;
        Stack.StackPush(pStack, pStartPos);

        while (!Stack.StackIsEmpty(pStack)) {
            PositionInfo pCurPos = Stack.StackPeek(pStack);
            if (IsExitPosition(pCurPos.r, pCurPos.c)) {
                break;
            }
            int nextState;
            if (pCurPos.state != PositionState.FINISHED) {
                nextState = ______Q1______;
            } else {
                nextState = PositionState.FINISHED;
            }
            //
            switch (nextState) {
            case PositionState.TO_RIGHT:
                pCurPos.dirStr = rightArrowUnicodeStr;
                pCurPos.dirStrHtml = rightArrowHtml;
                ______Q2______;
                break;
            case PositionState.TO_DOWN:
                pCurPos.dirStr = downArrowUnicodeStr;
                pCurPos.dirStrHtml = downArrowHtml;
                ______Q3______;
                break;
            case PositionState.TO_LEFT:
                pCurPos.dirStr = leftArrowUnicodeStr;
                pCurPos.dirStrHtml = leftArrowHtml;
                ______Q4______;
                break;
            case PositionState.TO_UP:
                pCurPos.dirStr = upArrowUnicodeStr;
                pCurPos.dirStrHtml = upArrowHtml;
                ______Q5______;
                break;
            case PositionState.FINISHED:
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
*/
// #endif



    ////////////////////////////// Maze2Dot (for visualizing the algorithm) ///////////////////////////////////////

    static void PrintHtmlTable(PrintStream dotFile) {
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
        try (PrintStream dotFile = new PrintStream(filePath)) {
            dotFile.printf("digraph %s { \n", graphName);
            dotFile.printf("Maze [shape=none, margin=0, label=< \n");

            PrintHtmlTable(dotFile);

            dotFile.printf("  >]; \n");
            dotFile.printf("} \n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: do nothing
        }
    }


    static void MazeGenOneImage(String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Maze2Dot(dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Sys.system(command);
    }
}
