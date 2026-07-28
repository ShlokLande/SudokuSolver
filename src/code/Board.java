package code;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class Board{
	
	/*The Sudoku Board is made of 9x9 cells for a total of 81 cells.
	 * In this program we will be representing the Board using a 2D Array of cells.
	 * 
	 */

	private Cell[][] board = new Cell[9][9];
	
	//The variable "level" records the level of the puzzle being solved.
	private String level = "";
	private Board[] save = new Board[81];
	
	
	public Cell[][] getBoard() {
		return board;
	}

	public void setBoard(Cell[][] board) {
		this.board = board;
	}

	///TODO: CONSTRUCTOR
	//This must initialize every cell on the board with a generic cell.  It must also assign all of the boxIDs to the cells
	public Board()
	{
		for(int x = 0; x < 9; x++)
			for(int y = 0 ; y < 9; y++)
			{
				board[x][y] = new Cell();
				board[x][y].setBoxID( 3*(x/3) + (y)/3+1);
			}
	}
	
	public void clearBoard() {
		for(int x = 0; x < 9; x++)
			for(int y = 0 ; y < 9; y++)
			{
				board[x][y].setNumber(0);
				for(int i = 1; i < 10; i++) {
					board[x][y].makeTrue(i);
				}
				
			}
	}
	

	
	///TODO: loadPuzzle
	/*This method will take a single String as a parameter.  The String must be either "easy", "medium" or "hard"
	 * If it is none of these, the method will set the String to "easy".  The method will set each of the 9x9 grid
	 * of cells by accessing either "easyPuzzle.txt", "mediumPuzzle.txt" or "hardPuzzle.txt" and setting the Cell.number to 
	 * the number given in the file.  
	 * 
	 * This must also set the "level" variable
	 * TIP: Remember that setting a cell's number affects the other cells on the board.
	 */
	public void loadPuzzle(String level) throws Exception
	{
		this.level = level;
		String fileName = "easyPuzzle.txt";
		if(level.contentEquals("medium"))
			fileName = "mediumPuzzle.txt";
		else if(level.contentEquals("hard"))
			fileName = "hardPuzzle.txt";
    else if(level.contentEquals("oni"))
			fileName = "oniPuzzle.txt";
		
		Scanner input = new Scanner (new File(fileName));
		
		for(int x = 0; x < 9; x++)
			for(int y = 0 ; y < 9; y++)
			{
				int number = input.nextInt();
				if(number != 0)
					solve(x, y, number);
			}
						
		input.close();
		
	}
	
	///TODO: isSolved
	/*This method scans the board and returns TRUE if every cell has been solved.  Otherwise it returns FALSE
	 * 
	 */
	public boolean isSolved()
	{
		for(int x = 0; x < 9; x ++) {
			for(int y = 0; y < 9; y++) {
				if(board[x][y].getNumber() == 0) {
					return false;
				}
			}
		}
		return true;
	}


	///TODO: DISPLAY
	/*This method displays the board neatly to the screen.  Please see the sample output from the assignment to see the format required.
	 */
	public void display()
	{
		for(int i = 0; i < 9; i++) {
			for(int j = 0; j < 9; j++) {
				System.out.print(board[i][j].getNumber() + " ");
			}
			System.out.println();
				
			
		}
	}
	
	///TODO: solve
	/*This method solves a single cell at x,y for number.  It also must adjust the potentials of the remaining cells in the same row,
	 * column, and box.
	 */
	public void solve(int x, int y, int number)
	{

	    board[x][y].setNumber(number);

	    for(int i = 0; i < 9; i++) {
	        if(i != y) {
	            board[x][i].cantBe(number);
	        }
	    }

	    for(int i = 0; i < 9; i++) {
	        if(i != x) {
	            board[i][y].cantBe(number);
	        }
	    }

	    int Box = board[x][y].getBoxID();
	    for(int i = 0; i < 9; i++) {
	        for(int j = 0; j < 9; j++) {
	            if((i != x || j != y) && board[i][j].getBoxID() == Box) {
	                board[i][j].cantBe(number);
	            }
	        }
	    }
	}

	
	
	//logicCycles() continuously cycles through the different logic algorithms until no more changes are being made.
	public void logicCycles() throws Exception {
	    int guesscount = 0;
	    boolean guessed = false;

	    while (!isSolved()) {
	        int changesMade;
	        do {
	            changesMade = 0;
	            changesMade += logic1();
	            changesMade += logic2();
	            changesMade += logic3();
	            changesMade += logic4();

	            if (errorFound()) {
	                // Backtrack
	            	clearBoard();
	                guesscount--;

	                // Restore from previous save
	                Board prevState = save[guesscount];
	                for (int x = 0; x < 9; x++) {
	                    for (int y = 0; y < 9; y++) {
	                        Cell savedCell = prevState.getBoard()[x][y];
	                        if (savedCell.getNumber() != 0) {
	                            solve(x, y, savedCell.getNumber());
	                        } else {
	                            for (int n = 1; n < 10; n++) {
	                                if (!savedCell.canBe(n)) {
	                                    board[x][y].cantBe(n);
	                                }
	                            }
	                        }
	                    }
	                }

	                // Eliminate previously guessed number to avoid infinite loop
	                outerloop:
	                for (int x = 0; x < 9; x++) {
	                    for (int y = 0; y < 9; y++) {
	                        if (board[x][y].getNumber() == 0) {
	                            int guess = board[x][y].getFirstPotential();
	                            board[x][y].cantBe(guess);
	                            guessed = true;
	                            break outerloop;
	                        }
	                    }
	                }
	            }
	        } while (changesMade != 0);

	        if (!isSolved()) {
	            // Save current state (deep copy)
	            Board copy = new Board();
	            for (int x = 0; x < 9; x++) {
	                for (int y = 0; y < 9; y++) {
	                    Cell current = board[x][y];
	                    if (current.getNumber() != 0) {
	                        copy.solve(x, y, current.getNumber());
	                    } else {
	                        for (int n = 1; n < 10; n++) {
	                            if (!current.canBe(n)) {
	                                copy.getBoard()[x][y].cantBe(n);
	                            }
	                        }
	                    }
	                }
	            }
	            save[guesscount] = copy;
	            guesscount++;

	            // Make a guess on an unsolved cell
	            outerloop:
	            for (int x = 0; x < 9; x++) {
	                for (int y = 0; y < 9; y++) {
	                    if (board[x][y].getNumber() == 0) {
	                        int guess = board[x][y].getFirstPotential();
	                        solve(x, y, guess);
	                        guessed = true;
	                        break outerloop;
	                    }
	                }
	            }
	        }
	    }
	}
	
	///TODO: logic1
	/*This method searches each row of the puzzle and looks for cells that only have one potential.  If it finds a cell like this, it solves the cell 
	 * for that number. This also tracks the number of cells that it solved as it traversed the board and returns that number.
	 */
	public int logic1()
	{
		int changesMade = 0;
		for(int i = 0; i < 9; i++) {
			for (int j = 0; j < 9; j++) {
				if(board[i][j].numberOfPotentials() == 1 && board[i][j].getNumber() == 0) {
					solve(i, j, board[i][j].getFirstPotential());
					changesMade++;
				}
			}
		}
		
		return changesMade;
					
	}
	
	///TODO: logic2
	/*This method searches each row for a cell that is the only cell that has the potential to be a given number.  If it finds such a cell and it
	 * is not already solved, it solves the cell.  It then does the same thing for the columns.This also tracks the number of cells that 
	 * it solved as it traversed the board and returns that number.
	 */
	
	public int logic2() {
	    int changesMade = 0;

	    // Check rows
	    for (int row = 0; row < 9; row++) {
	        for (int num = 1; num <= 9; num++) {
	            int count = 0;
	            int colIndex = -1;
	            for (int col = 0; col < 9; col++) {
	                if (board[row][col].canBe(num) && board[row][col].getNumber() == 0) {
	                    count++;
	                    colIndex = col;
	                }
	            }
	            if (count == 1) {
	                solve(row, colIndex, num);
	                changesMade++;
	            }
	        }
	    }

	    // Check columns
	    for (int col = 0; col < 9; col++) {
	        for (int num = 1; num <= 9; num++) {
	            int count = 0;
	            int rowIndex = -1;
	            for (int row = 0; row < 9; row++) {
	                if (board[row][col].canBe(num) && board[row][col].getNumber() == 0) {
	                    count++;
	                    rowIndex = row;
	                }
	            }
	            if (count == 1) {
	                solve(rowIndex, col, num);
	                changesMade++;
	            }
	        }
	    }

	    return changesMade;
	}

	
	///TODO: logic3
	/*This method searches each box for a cell that is the only cell that has the potential to be a given number.  If it finds such a cell and it
	 * is not already solved, it solves the cell. This also tracks the number of cells that it solved as it traversed the board and returns that number.
	 */
	public int logic3()
	{
	
		int changesMade = 0;
		for(int bid = 1; bid < 10; bid++) {
			
			for(int num = 1; num < 10; num++) {
				int count = 0;
				int row = 8964;
				int col = -1;
				for(int i = 0; i < 9; i++) {
					for (int j = 0; j < 9; j++) {
						if(board[i][j].getBoxID() == bid && board[i][j].canBe(num) && board[i][j].getNumber() == 0) {
							col = j;
							row = i;
							count ++;
						}
						
					}
	
				}
				if(count == 1) {
					solve(row, col, num);
					changesMade++;
				}
			}
		}
		return changesMade;
	}
	
	
	///TODO: logic4
		/*This method searches each row for the following conditions:
		 * 1. There are two unsolved cells that only have two potential numbers that they can be
		 * 2. These two cells have the same two potentials (They can't be anything else)
		 * 
		 * Once this occurs, all of the other cells in the row cannot have these two potentials.  Write an algorithm to set these two potentials to be false
		 * for all other cells in the row.
		 * 
		 * Repeat this process for columns and rows.
		 * 
		 * This also tracks the number of cells that it solved as it traversed the board and returns that number.
		 */
	public int logic4()
	{
		int changesMade = 0;
		for(int i = 0; i < 9; i++) {
			int num1 = 0;
			int num2 = 0;
			int row = -1;
			int col = -1;
			int row2 = -1;
			int col2 = -1;
			for(int j = 0; j < 9; j++) {
				if(row > 0 && board[i][j].numberOfPotentials() == 2 && board[i][j].getFirstPotential() == board[row][col].getFirstPotential() && board[i][j].getSecondPotential() == board[row][col].getSecondPotential()) {
					num1 = board[i][j].getFirstPotential();
					num2 = board[i][j].getSecondPotential();
					row2 = i;
					col2 = j;
				}
				if(board[i][j].numberOfPotentials() == 2) {
					row = i;
					col = j;
				}
			}
			if(num1 > 0 && num2 > 0) {
				for(int x = 0; x < 9; x++) {
					if(x != col && x != col2) {
						board[i][x].cantBe(num1);
						board[i][x].cantBe(num2);
						changesMade++;
					}
				}
			}
		}
		
		for(int i = 0; i < 9; i++) {
			int num1 = 0;
			int num2 = 0;
			int row = -1;
			int col = -1;
			int row2 = -1;
			int col2 = -1;
			for(int j = 0; j < 9; j++) {
				if(row > 0 && board[j][i].numberOfPotentials() == 2 && board[j][i].getFirstPotential() == board[row][col].getFirstPotential() && board[j][i].getSecondPotential() == board[row][col].getSecondPotential()) {
					num1 = board[j][i].getFirstPotential();
					num2 = board[j][i].getSecondPotential();
					row2 = j;
					col2 = i;
				}
				if(board[j][i].numberOfPotentials() == 2) {
					row = j;
					col = i;
				}
			}
			if(num1 > 0 && num2 > 0) {
				for(int x = 0; x < 9; x++) {
					if(x != col && x != col2) {
						board[x][i].cantBe(num1);
						board[x][i].cantBe(num2);
						changesMade++;
					}
				}
			}
		}
		
		for (int boxRow = 0; boxRow < 3; boxRow++) {
			for (int boxCol = 0; boxCol < 3; boxCol++) {
				List<int[]> pairs = new ArrayList<>();

				for (int i = 0; i < 3; i++) {
					for (int j = 0; j < 3; j++) {
						int row = boxRow * 3 + i;
						int col = boxCol * 3 + j;
						if (board[row][col].getNumber() == 0 && board[row][col].numberOfPotentials() == 2) {
							pairs.add(new int[]{row, col});
						}
					}
				}

				for (int i = 0; i < pairs.size(); i++) {
					for (int j = i + 1; j < pairs.size(); j++) {
						int[] cell1 = pairs.get(i);
						int[] cell2 = pairs.get(j);

						Set<Integer> pot1 = board[cell1[0]][cell1[1]].getPotentials();
						Set<Integer> pot2 = board[cell2[0]][cell2[1]].getPotentials();

						if (pot1.equals(pot2)) {
							for (int a = 0; a < 3; a++) {
								for (int b = 0; b < 3; b++) {
									int row = boxRow * 3 + a;
									int col = boxCol * 3 + b;

									if ((row == cell1[0] && col == cell1[1]) || (row == cell2[0] && col == cell2[1]))
										continue;

									if (board[row][col].getNumber() == 0) {
										for (int value : pot1) {
											if (board[row][col].canBe(value)) {
												board[row][col].cantBe(value);
												changesMade++;
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}
		return changesMade;
	}
	
	
	///TODO: errorFound
	/*This method scans the board to see if any logical errors have been made.  It can detect this by looking for a cell that no longer has the potential to be 
	 * any number.
	 */
	public boolean errorFound()
	{
		for(int i = 0; i < 9; i ++) {
			for(int j = 0; j < 9; j++) {
				if(board[i][j].numberOfPotentials() == 0) {
					return true;
				}
			}
		}
		return false;
	}
	
	
	
	
}