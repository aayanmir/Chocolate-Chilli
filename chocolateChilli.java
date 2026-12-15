import java.util.Random;
import java.util.Scanner;
import java.io.*;

class ComputersMoves{
    boolean moveOne;
    boolean moveTwo;
    boolean moveThree;
}//END class computersMoves


public class chocolateChilli {

    // Runs the game, handles saved memory and prints the results.
    public static void main(String[] args) throws IOException {

        Scanner scanner = new Scanner(System.in);
        String answer;
        String name;
        int initial;
        int[] winners;
        ComputersMoves[] computerMemory;

        winners = initialiseWinners();
        explainRules();
        name = getName();
        initial = getInitial(name);

        System.out.println("Do you wish to load previous computer memory? (Y/N)");
        answer = scanner.nextLine();

        while (!answer.equals("Y") && !answer.equals("N")){
            System.out.println("Please enter Y/N");
            System.out.println("Do you wish to load previous computer memory? (Y/N)");
            answer = scanner.nextLine();
        }
        if (answer.equals("Y") && !memoryFileExists()) {
            System.out.println("No saved memory found. Starting fresh.");
            answer = "N";
        }

        if (answer.equals("Y")) {
            computerMemory = loadMemory();
            if (computerMemory.length != initial + 1) {
                System.out.println("Saved memory does not match your starting amount. Starting fresh.");
                computerMemory = computersMoves(initial);
            }
        } else {
            computerMemory = computersMoves(initial);
        }

        printStartingInfo(name, initial);

        playAllGames(winners, initial, computerMemory);
        saveMemory(computerMemory);

        printWinners(winners);
        return;
    } // END main

    // Plays one game per array slot and records who won each.
    public static void playAllGames(int[] winners, int initial, ComputersMoves[] computerMemory){

        for (int i = 0; i < winners.length; i++) {
            System.out.println("========== GAME " + (i + 1) + " ==========");
            winners[i] = playOneGame(initial, computerMemory);
        }
        return;
    } // END playAllGames


    // Plays one full game, teaching the computer from any loss. Returns 1 if user won, 2 if computer won.
    public static int playOneGame(int initial, ComputersMoves[] computerMemory){
        final int MAX_MOVE = 3;
        int remaining = initial;
        int lastPosition = initial;
        int lastMove = 0;
        int winner = 0;
        int position;

        while (remaining > 0) {
            position = remaining;
            remaining = computersTurn(position, computerMemory);
            checkEnd(remaining);

            if (remaining > 0) {
                lastPosition = position;
                lastMove = position - remaining;
                remaining = playersTurn(remaining, MAX_MOVE);
                checkEnd(remaining);

                if (remaining == 0) {
                    updateComputerMemory(lastPosition, lastMove, computerMemory);
                    announceUserWon();
                    winner = 1;
                }
            } else if (remaining == 0) {
                announceComputerWon();
                winner = 2;
            } else {
                updateComputerMemory(lastPosition, lastMove, computerMemory);
                announceComputerResigned();
                winner = 1;
            }
        }

        return winner;
    } // END playOneGame

        // Says the user won by taking the last chocolate.
    public static void announceUserWon(){
        System.out.println("You have won!");
        System.out.println("I will eat the chilli!");
        return;
    } // END announceUserWon


    // Says the computer won.
    public static void announceComputerWon(){
        System.out.println("I have won!");
        System.out.println("You must eat the chilli!");
        return;
    } // END announceComputerWon


    // Says the user won because the computer resigned.
    public static void announceComputerResigned(){
        System.out.println("You have won!");
        System.out.println("I must eat the chilli!");
        return;
    } // END announceComputerResigned

    // Prints the rules of the game.
    public static void explainRules(){
        System.out.println("Welcome to Chocolate Chilli!");
        System.out.println("There is a pile of chocolates on the table.");
        System.out.println("We take turns to eat 1, 2 or 3 chocolates.");
        System.out.println("Whoever eats the LAST chocolate wins.");
        System.out.println("If it's your turn and none are left, you eat the chilli!");
        return;
    }//END explainRules

    // Asks for and returns the user's name.
    public static String getName(){
        String name;
        Scanner scanner = new Scanner(System.in);
        System.out.println("What is your name? ");
        name = scanner.nextLine();
        return name;
    }//END getName

    // Returns true if the text is 1 to 9 digits and nothing else.
    public static boolean isInteger(String text){
        final int MAX_DIGITS = 9;
        boolean valid = text.length() >= 1 && text.length() <= MAX_DIGITS;

        for (int i = 0; valid && i < text.length(); i++) {
            if (!Character.isDigit(text.charAt(i))) {
                valid = false;
            }
        }

        return valid;
    }//END isInteger

    // Asks the message, then keeps asking until the user enters a whole number. Returns it.
    public static int inputInt(String message){
        Scanner scanner = new Scanner(System.in);
        String text;

        System.out.println(message);
        text = scanner.nextLine();

        while (!isInteger(text)) {
            System.out.println("That is not a whole number. Please enter digits only.");
            text = scanner.nextLine();
        }

        return Integer.parseInt(text);
    }//END inputInt

    // Asks for and returns the starting number of chocolates.
    public static int getInitial(String name){
        int startingAmount;

        startingAmount = inputInt(name + " how many chocolates do you wish to start with? ");

        while (startingAmount < 1){
            System.out.println("Please enter a valid number");
            startingAmount = inputInt("How many chocolates do you wish to start with? ");
        }

        return startingAmount;
    }//END getInitial

    // Prints the thank-you and starting info.
    public static void printStartingInfo(String name, int initial){
        System.out.println("Thanks " + name + "! There are " + initial + " chocolates on the table. I will go first.");
        return;
    }//END printStartingInfo

    // Returns chocolates left after taking some.
    public static int calculation(int initial, int dice){
        int answer;
        answer = initial - dice;
        return answer;
    }//END calculation

    // Prints how many chocolates are left.
    public static void printRemaining(int remaining){
        System.out.println("There are " + remaining + " chocolates left. ");
        return;
    }//END printRemaining


    // Returns a random dice roll from 1 to 3.
    public static int diceRoll(){

        Random stream_of_random_numbers = new Random();
        int random1to3 = 1 + stream_of_random_numbers.nextInt(3);
        return random1to3;
    }//END diceRoll

    // Prints whether the game has ended or continues.
    public static void checkEnd(int chocolates){
        if (chocolates <= 0) {
            System.out.println("The game has ended.");
        }else {
        System.out.println("The game continues.");
        }
        return;
    }//END checkEnd

    // Asks for and returns the number of chocolates the user takes.
    public static int getMove(){
        int answer;

        answer = inputInt("How many would you like to take now? ");

        return answer;
    }//END getMove

    //Acts as the computers turn in the game
    public static int computersTurn(int chocolates, ComputersMoves[] computerMemory){
        int dice = diceRoll();
        int remaining;
        if (getMoveOne(computerMemory[chocolates]) == false && getMoveTwo(computerMemory[chocolates]) == false && getMoveThree(computerMemory[chocolates]) == false) {
            System.out.println("I RESIGN!");
            return -1;
        }
        while (dice > chocolates || dice == 1 && getMoveOne(computerMemory[chocolates]) == false || dice == 2 && getMoveTwo(computerMemory[chocolates]) == false || dice == 3 && getMoveThree(computerMemory[chocolates]) == false) {
            dice = diceRoll();
        }
        System.out.println(" I take " + dice + " chocolates.");
        remaining = calculation(chocolates, dice);
        printRemaining(remaining);
        return remaining;
    }//END computersTurn
    
    // Allows for the user to have a turn.
    public static int playersTurn(int chocolates, int maxMove) {

        int move;
        int remaining;

        move = getMove();
        while (move < 1 || move > maxMove || move > chocolates) {
            System.out.println("Invalid move. Please try again.");
            move = getMove();
        }

        remaining = calculation(chocolates, move);
        printRemaining(remaining);
        return remaining;
    } // END playersTurn

    //Asks the user how many games they wish to play.
    public static int getNumberOfGames(){
        int answer;

        answer = inputInt("How many games do you wish to play?");

        while (answer <= 0) {
            System.out.println("Please enter a valid number of games to play.");
            answer = inputInt("How many games do you wish to play?");
        }

        return answer;
    }//END getNumberOfGames

    //Initialises the array which stores the winners of the games
    public static int[] initialiseWinners(){
        int games = getNumberOfGames();
        int[] winners = new int[games];
        return winners;
    }//END initialiseWinners


    //Prints the amount of times the computer or user wins
    public static void printWinners(int[] winners){
        int computersWins = 0;
        int usersWins = 0;
        for(int i = 0; i < winners.length; i++){
            if (winners[i] == 1) {
                usersWins = usersWins + 1;
            }else if(winners[i] == 2){
                computersWins = computersWins + 1;
            }
        }
        System.out.println("You have won " +  usersWins + " times however, I have won " + computersWins + " times.");
        if (computersWins > usersWins) {
            System.out.println("I am the winner of the games!");
        }else if (usersWins > computersWins) {
            System.out.println("You are the winner of the games!");
        }else{
            System.out.println("The result is a draw");
        }
        return ;
    }//END printWinners

    // Makes a list saying which moves (1, 2 or 3) the computer can take for each pile size.
    public static ComputersMoves[] computersMoves(int initial){
        ComputersMoves[] computersMoves = new ComputersMoves[initial + 1];
        for(int i = 0; i < computersMoves.length; i++){
            computersMoves[i] = createComputersMoves(true, true, true);
        }
        setMoveOne(computersMoves[0], false);
        setMoveTwo(computersMoves[0], false);
        setMoveThree(computersMoves[0], false);
        setMoveOne(computersMoves[1], true);
        setMoveTwo(computersMoves[1], false);
        setMoveThree(computersMoves[1], false);
        if (computersMoves.length > 2) {
            setMoveOne(computersMoves[2], true);
            setMoveTwo(computersMoves[2], true);
            setMoveThree(computersMoves[2], false);   
        }  
        return computersMoves;    

    }//END computersMoves

    // Marks a move as false if it led to a loss so the computer won't pick it again.
    public static void updateComputerMemory(int position, int move, ComputersMoves[] computerMemory) {
        if (move == 1) {
            setMoveOne(computerMemory[position], false);
        }else if (move == 2) {
            setMoveTwo(computerMemory[position], false);
        }else if (move == 3) {
            setMoveThree(computerMemory[position], false);
        }
        return;

    }//END updateComputerMemory

    //This writes the contents of the array onto a file
    public static void saveMemory(ComputersMoves[] computerMemory) throws IOException{
        String filename = "computerMemory.csv";
        PrintWriter memory_file = new PrintWriter(new FileWriter(filename));
        memory_file.println(computerMemory.length);
        for(int i = 0; i < computerMemory.length; i++){
            memory_file.println(getMoveOne(computerMemory[i]) + "," + getMoveTwo(computerMemory[i]) + "," + getMoveThree(computerMemory[i]));
        }
        memory_file.close();
        return;
    }//END saveMemory

    // Reads the computer's saved memory from a file into an array
    public static ComputersMoves[] loadMemory() throws IOException{
        String filename = "computerMemory.csv";
        String[] items;
        BufferedReader inputStream = new BufferedReader(new FileReader(filename));
        String s = inputStream.readLine();
        int amount = Integer.parseInt(s);
        ComputersMoves[] computerMemory = new ComputersMoves[amount];
        for(int i = 0; i < computerMemory.length; i++){
            s = inputStream.readLine();
            items = s.split(",");
            computerMemory[i] = createComputersMoves(
            Boolean.parseBoolean(items[0]),
            Boolean.parseBoolean(items[1]),
            Boolean.parseBoolean(items[2])
            );
        }
        inputStream.close();
        return computerMemory;
    }//END loadMemory


    // Returns true if the saved computer memory file exists and is not empty.
    public static boolean memoryFileExists(){
        String filename = "computerMemory.csv";
        File memory_file = new File(filename);
        boolean exists = memory_file.exists() && memory_file.length() > 0;

        return exists;
    }//END memoryFileExists

  /*
     * ADT: ComputersMoves
     *
     * Represents which moves the computer may still take for ONE pile size.
     * Each of the three moves (take 1, 2 or 3 chocolates) is either allowed
     * (true) or has been learned to lose (false).
     *
     * Operations:
     *   ComputersMoves createComputersMoves(boolean moveOne, boolean moveTwo, boolean moveThree)
     *       - Creates and returns a record with the three moves set as given.
     *   boolean getMoveOne(ComputersMoves moves)
     *   boolean getMoveTwo(ComputersMoves moves)
     *   boolean getMoveThree(ComputersMoves moves)
     *       - Return whether taking 1 / 2 / 3 chocolates is allowed.
     *   void setMoveOne(ComputersMoves moves, boolean value)
     *   void setMoveTwo(ComputersMoves moves, boolean value)
     *   void setMoveThree(ComputersMoves moves, boolean value)
     *       - Set whether taking 1 / 2 / 3 chocolates is allowed.
     *
     * The fields of ComputersMoves are only accessed inside these methods.
     */


    // Creates a ComputersMoves record storing the computer's three moves.
    public static ComputersMoves createComputersMoves(boolean moveOne, boolean moveTwo, boolean moveThree){
        ComputersMoves moves = new ComputersMoves();
        moves.moveOne = moveOne;
        moves.moveTwo = moveTwo;
        moves.moveThree = moveThree;
        return moves;
    }//END createComputersMoves

    // Returns the first move stored in the given ComputersMoves record.
    public static boolean getMoveOne(ComputersMoves moves){
        return moves.moveOne;
    }//END getMoveOne

    // Returns the second move stored in the given ComputersMoves record.
    public static boolean getMoveTwo(ComputersMoves moves){
        return moves.moveTwo;
    }//END getMoveTwo

    // Returns the third move stored in the given ComputersMoves record.
    public static boolean getMoveThree(ComputersMoves moves){
        return moves.moveThree;
    }//END getMoveThree

    // Sets the first move in the given ComputersMoves record.
    public static void setMoveOne(ComputersMoves moves, boolean value){
        moves.moveOne = value;
        return;
    }//END setMoveOne

    // Sets the second move in the given ComputersMoves record.
    public static void setMoveTwo(ComputersMoves moves, boolean value){
        moves.moveTwo = value;
        return;
    }//END setMoveTwo

    // Sets the third move in the given ComputersMoves record.
    public static void setMoveThree(ComputersMoves moves, boolean value){
        moves.moveThree = value;
        return;
    }//END setMoveThree


}// END class chocolateChilli