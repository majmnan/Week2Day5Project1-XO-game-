import java.util.InputMismatchException;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    static Scanner in = new Scanner(System.in);
    public static void main(String[] args) {
        //prepare
        int playerScore = 0;
        int computerScore = 0;
        int level = 0;


        //choosing a level
        System.out.println("1- Normal (Computer plays randomly)\n" +
                "2- Hard (Computer will plays logically but you still can wins)\n" +
                "3- Impossible (Computer will starts, and tie is the maximum thing you can do.)\n" +
                "Choose from the above Levels: ");
        while (level == 0) {
            try {
                int inputNum = in.nextInt();
                if (inputNum > 0 && inputNum <= 3)
                    level = inputNum;
                else
                    throw new RuntimeException("You entered invalid number. Please enter 1,2 or 3:");
            } catch (InputMismatchException e) {
                System.out.println("You entered a string!, please enter 1,2 or 3");
                in.nextLine();
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
            }
        }


        //3 rounds loop
        for(int i =0; i<3; i++){
            System.out.println("A round starts");
            char[][] board = new char[3][3];
            char currentPlayer = 0;
            if(level < 3) { //to select who to start if level isn't impossible
                System.out.println("Who will start? (1 for you 2 for computer)");
                while (currentPlayer == 0) {
                    try {
                        currentPlayer = switch (in.nextInt()) {
                            case 1 -> 'X';
                            case 2 -> 'O';
                            default -> throw new RuntimeException("You entered invalid number. Please enter 1 or 2:");
                        };
                    } catch (InputMismatchException e) {
                        System.out.println("You entered a string!, please enter 1 or 2");
                        in.nextLine();
                    } catch (RuntimeException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
            else
                currentPlayer = 'O';

            char winner = switch (level) { //function depends on the level
                case 1 -> normalLevel(board,currentPlayer);
                case 2 -> hardLevel(board,currentPlayer,0);
                default -> impossibleLevel(board);
            };

            displayTheBoard(board); //last display of the board after 1 of players wins
            if(winner == 'X'){ //display the winner of the round
                System.out.println("You win a round!");
                playerScore++;
            }
            else if(winner == 'O'){
                System.out.println("Computer wins a round");
                computerScore++;
            } else {
                System.out.println("It's a tie");
            }

            //stop if a player wins two round
            if(playerScore == 2){
                break;
            }
            else if(computerScore == 2){
                break;
            }
        }

        //display the winner of the three round
        if(playerScore > computerScore){
            System.out.println("You win the whole game!");
        }
        else if(computerScore > playerScore){
            System.out.println("The computer wins the whole game!");
        } else {
            System.out.println("The whole result is tie!");
        }
    }


    public static char impossibleLevel(char[][] board) {
        displayTheBoard(board);
        System.out.println("----Computer turn: ----");
        board[0][0] = 'O';
        displayTheBoard(board);

        try {
            System.out.println("\nchoose a place from the board: ");
            int playerFirstChoice = in.nextInt() - 1;
            board[playerFirstChoice / 3][playerFirstChoice % 3] = 'X';
            displayTheBoard(board);

            System.out.println("----Computer turn: ----");
            if (playerFirstChoice == 2 || playerFirstChoice == 6 || playerFirstChoice == 8 || playerFirstChoice == 1 || playerFirstChoice == 3) {
                if (playerFirstChoice != 2 && playerFirstChoice != 1) {
                    board[0][2] = 'O';
                } else {
                    board[2][0] = 'O';
                }
                displayTheBoard(board);
                System.out.println("\nchoose a place from the board: ");
                int playerSecondChoice = in.nextInt() - 1;
                if (board[playerSecondChoice / 3][playerSecondChoice % 3] != 0) {
                    throw new RuntimeException("You can't overrife the board");
                }
                board[playerSecondChoice / 3][playerSecondChoice % 3] = 'X';
                displayTheBoard(board);

                int computerThirdChoice = checkIfPlayer1StepWin('O', board);
                if (computerThirdChoice != -1) {
                    board[computerThirdChoice / 3][computerThirdChoice % 3] = 'O';
                    displayTheBoard(board);
                    return 'O';
                }
                if(playerFirstChoice == 2 || playerFirstChoice == 6) {
                    computerThirdChoice = 8;
                }
                else if(playerFirstChoice == 8){
                    computerThirdChoice = 6;
                } else {
                    computerThirdChoice = 4;
                }
                board[computerThirdChoice / 3][computerThirdChoice % 3] = 'O';
                displayTheBoard(board);
                return hardLevel(board, 'X', 5);

            } else if (playerFirstChoice == 5 || playerFirstChoice == 7) {
                board[1][1] = 'O';
                displayTheBoard(board);
                return hardLevel(board, 'X', 3);
            } else if (playerFirstChoice == 4) {
                board[2][2] = 'O';
                displayTheBoard(board);
                return hardLevel(board, 'X', 3);
            } else {
                throw new RuntimeException("You can't override the board!");
            }
        }catch (InputMismatchException e){
            System.out.println("your input should be a number");
            in.nextLine();
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
        return 0;
    }


    public static char hardLevel(char[][] board, char currentPlayer, int fromTurn) {
        for(int i = fromTurn; i<9; i++) {
            displayTheBoard(board);
            int chosenPlace;
            try {
                if (currentPlayer == 'X') {
                    System.out.println("\nchoose a place from the board: ");
                    chosenPlace = in.nextInt() - 1;
                } else {
                    System.out.println("\n----Computer turn: ----");
                    int tryPlace = checkIfPlayer1StepWin('O',board);
                    if(tryPlace != -1){
                        chosenPlace = tryPlace;
                    }else{
                        tryPlace = checkIfPlayer1StepWin('X',board);
                        if(tryPlace != -1){
                            chosenPlace = tryPlace;
                        }
                        else{
                            tryPlace = checkIfPlayer2StepsWin('O',board);
                            if(tryPlace != -1){
                                chosenPlace = tryPlace;
                            }
                            else {
                                chosenPlace = (int)(Math.random()*9);
                            }
                        }
                    }
                }


                int row = chosenPlace / 3;
                int column = chosenPlace % 3;
                if (board[row][column] != 0) {
                    if (currentPlayer == 'X')
                        throw new RuntimeException("You entered a used place!");
                    else
                        continue;
                }


                board[row][column] = currentPlayer;
                if (checkWins(board, row, column, currentPlayer)) {
                    return currentPlayer;
                }


                if (currentPlayer == 'X') {
                    currentPlayer = 'O';
                } else {
                    currentPlayer = 'X';
                }


            } catch (InputMismatchException e) {
                System.out.println("Your input should be a number");
                i--;
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
                i--;
            }
        }
        return 't';
    }


    public static char normalLevel(char[][] board, char currentPlayer){
        for(int i = 0; i<9; i++) {
            displayTheBoard(board);
            int chosenPlace;
            try {
                if (currentPlayer == 'X') {
                    System.out.println("\nchoose a place from the board: ");
                    chosenPlace = in.nextInt() - 1;
                } else {
                    System.out.println("----Computer turn: ----");
                    chosenPlace = (int) (Math.random() * 9);
                }


                int row = chosenPlace / 3;
                int column = chosenPlace % 3;
                if(board[row][column] != 0){
                    if(currentPlayer == 'X')
                        throw new RuntimeException("You entered a used place!");
                    else
                        continue;
                }


                board[row][column] = currentPlayer;
                if (checkWins(board, row, column, currentPlayer)) {
                   return currentPlayer;
                }


                if (currentPlayer == 'X') {
                    currentPlayer = 'O';
                }
                else{
                    currentPlayer = 'X';
                }


            }catch (InputMismatchException e){
                System.out.println("Your input should be a number");
                i--;
            } catch (RuntimeException e) {
                System.out.println(e.getMessage());
                i--;
            }

        }
        return 't';
    }

    public static boolean checkWins( char[][] board, int row, int column, char player){
        return checkWinsRow(board, row, player) || checkWinsColumn(board, column, player) || checkWinsDiag(board, row,column,player);
    }


    public static boolean checkWinsRow(char[][] board, int row, char player){
        for(int i = 0; i<3; i++){
            if(board[row][i] != player){
                return false;
            }
        }
        return true;
    }


    public static boolean checkWinsColumn(char[][] board, int column, char player){
        for(int i = 0; i<3; i++){
            if(board[i][column] != player){
                return false;
            }
        }
        return true;
    }


    public static boolean checkWinsDiag(char[][] board, int row, int column, char player){

        if(row == column){
            if(board[0][0] == player && board[1][1] == player && board[2][2] == player)
                return true;
        }
        if(Math.abs(row - column) == 2 || (row == 1 && column == 1)){
            if(board[0][2] == player && board[1][1] == player && board[2][0] == player)
                return true;
        }
        return false;
    }


    public static void displayTheBoard(char[][] board){
        for(int i =0; i<board.length; i++){
            System.out.println("     |     |     ");
            for(int j = 0; j<board[i].length; j++){

                if(board[i][j] == 0){
                    System.out.print("  " + (i*3 +j +1) + "  ");
                }
                else {
                    System.out.print("  " + board[i][j] + "  ");
                }
                if(j == board[i].length-1)
                    continue;
                System.out.print("|");

            }
            System.out.println("\n     |     |     ");
            if(i == board.length-1)
                continue;
            System.out.println("-----◆-----◆-----");
        }
    }

    //additional algorithm for additional work
    public static int checkIfPlayer1StepWin(char p, char[][] board){
        int i;
        for(i = 0; i<=8; i++){
            int row = i/3;
            int column = i%3;
            if(board[row][column] == 0) {
                board[row][column] = p;
                if (checkWins(board, row, column, p)) {
                    board[row][column] = 0;
                    return i;
                }
                board[row][column] = 0;
            }
        }
        return -1;
    }

    public static int checkIfPlayer2StepsWin(char p, char[][] board){
        int i;
        for(i = 0; i<=8; i++){
            int row = i/3;
            int column = i%3;
            if(board[row][column] == 0) {
                board[row][column] = p;
                if (checkIfPlayer1StepWin(p, board) != 0) {
                    board[row][column] = 0;
                    return i;
                }
                board[row][column] = 0;
            }
        }
        return -1;
    }


}
