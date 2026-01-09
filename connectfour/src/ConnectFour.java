import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConnectFour extends JFrame {
    // Game constants
    private static final int ROWS = 6;
    private static final int COLS = 7;
    private static final int CELL_SIZE = 70;

    // Colors
    private static final Color BOARD_COLOR = new Color(30, 144, 255);
    private static final Color EMPTY_COLOR = Color.WHITE;
    private static final Color PLAYER1_COLOR = new Color(255, 50, 50);
    private static final Color PLAYER2_COLOR = new Color(255, 215, 0);

    // Game state
    private char[][] board;
    private char currentPlayer;
    private boolean gameOver;
    private boolean vsComputerMode;
    private int lastMoveRow = -1;
    private int lastMoveCol = -1;

    // UI Components
    private BoardPanel boardPanel;
    private JLabel statusLabel;
    private JButton[] columnButtons;
    private JButton newGameButton;
    private JButton vsFriendButton;
    private JButton vsComputerButton;
    private JLabel player1Indicator;
    private JLabel player2Indicator;

    public ConnectFour() {
        setTitle("Connect Four");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        initializeGame();
        createUI();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
        setVisible(true);
    }

    private void initializeGame() {
        board = new char[ROWS][COLS];
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                board[i][j] = ' ';
            }
        }
        currentPlayer = 'R';
        gameOver = false;
        vsComputerMode = false;
        lastMoveRow = -1;
        lastMoveCol = -1;
    }

    private void createUI() {
        // Create top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("CONNECT FOUR", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Comic Sans MS", Font.BOLD, 26));
        titleLabel.setForeground(new Color(0, 51, 102));
        topPanel.add(titleLabel, BorderLayout.NORTH);

        // Status label
        statusLabel = new JLabel("RED Player's Turn", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Arial", Font.BOLD, 20));
        statusLabel.setForeground(Color.RED);
        topPanel.add(statusLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Create center panel
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);

        // Player indicators panel
        JPanel playerIndicatorsPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        playerIndicatorsPanel.setBackground(Color.WHITE);
        playerIndicatorsPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        player1Indicator = createPlayerIndicator("PLAYER 1 (RED)", PLAYER1_COLOR, true);
        JLabel vsLabel = new JLabel("VS", SwingConstants.CENTER);
        vsLabel.setFont(new Font("Arial", Font.BOLD, 16));
        vsLabel.setForeground(Color.BLUE);

        player2Indicator = createPlayerIndicator("PLAYER 2 (YELLOW)", PLAYER2_COLOR, false);

        playerIndicatorsPanel.add(player1Indicator);
        playerIndicatorsPanel.add(vsLabel);
        playerIndicatorsPanel.add(player2Indicator);

        centerPanel.add(playerIndicatorsPanel, BorderLayout.NORTH);

        // Create board panel
        boardPanel = new BoardPanel();
        boardPanel.setBorder(BorderFactory.createLineBorder(Color.BLUE, 3));
        centerPanel.add(boardPanel, BorderLayout.CENTER);

        // Create column buttons panel
        JPanel columnPanel = new JPanel(new GridLayout(1, COLS, 5, 0));
        columnPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        columnPanel.setOpaque(false);

        columnButtons = new JButton[COLS];
        for (int i = 0; i < COLS; i++) {
            final int column = i;
            columnButtons[i] = new JButton("DROP");
            columnButtons[i].setFont(new Font("Arial", Font.BOLD, 12));
            columnButtons[i].setBackground(new Color(70, 130, 180));
            columnButtons[i].setForeground(Color.WHITE);
            columnButtons[i].setFocusPainted(false);
            columnButtons[i].setBorder(BorderFactory.createRaisedBevelBorder());
            columnButtons[i].setToolTipText("Column " + (i + 1));

            columnButtons[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    handlePlayerMove(column);
                }
            });

            columnButtons[i].addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    columnButtons[column].setBackground(new Color(100, 149, 237));
                }

                public void mouseExited(MouseEvent e) {
                    columnButtons[column].setBackground(new Color(70, 130, 180));
                }
            });

            columnPanel.add(columnButtons[i]);
        }
        centerPanel.add(columnPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // Create control panel
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setBackground(new Color(230, 230, 250));
        controlPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create game mode buttons
        vsFriendButton = createControlButton("PLAY vs FRIEND", new Color(60, 179, 113));
        vsFriendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setGameMode(false);
            }
        });

        vsComputerButton = createControlButton("PLAY vs COMPUTER", new Color(72, 61, 139));
        vsComputerButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                setGameMode(true);
            }
        });

        newGameButton = createControlButton("NEW GAME", new Color(220, 20, 60));
        newGameButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startNewGame();
            }
        });

        controlPanel.add(vsFriendButton);
        controlPanel.add(vsComputerButton);
        controlPanel.add(newGameButton);

        add(controlPanel, BorderLayout.SOUTH);

        // Set initial game mode
        setGameMode(false);
    }

    private JLabel createPlayerIndicator(String text, Color bgColor, boolean isActive) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setOpaque(true);
        label.setBackground(bgColor);
        label.setForeground(Color.BLACK);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(isActive ? Color.BLACK : Color.GRAY, 3),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return label;
    }

    private JButton createControlButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createRaisedBevelBorder(),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(bgColor.brighter());
            }

            public void mouseExited(MouseEvent e) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void handlePlayerMove(int column) {
        if (gameOver) {
            showMessage("Game Over! Start a new game to play again.");
            return;
        }

        if (column < 0 || column >= COLS) {
            return;
        }

        if (board[0][column] != ' ') {
            showMessage("Column " + (column + 1) + " is full! Choose another column.");
            return;
        }

        makeMove(column);

        if (vsComputerMode && !gameOver && currentPlayer == 'Y') {
            Timer timer = new Timer(1000, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    makeComputerMove();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void makeMove(int column) {
        for (int row = ROWS - 1; row >= 0; row--) {
            if (board[row][column] == ' ') {
                board[row][column] = currentPlayer;
                lastMoveRow = row;
                lastMoveCol = column;

                updatePlayerIndicators();

                if (checkWin(row, column)) {
                    gameOver = true;
                    String winner = currentPlayer == 'R' ? "RED" : "YELLOW";
                    statusLabel.setText(winner + " WINS!");
                    statusLabel.setForeground(currentPlayer == 'R' ? Color.RED : Color.YELLOW);

                    boardPanel.repaint();

                    showMessage(winner + " PLAYER WINS!\n\nClick 'New Game' to play again!");
                    disableColumnButtons();
                }
                else if (isBoardFull()) {
                    gameOver = true;
                    statusLabel.setText("IT'S A DRAW!");
                    statusLabel.setForeground(Color.GRAY);
                    showMessage("Game ended in a draw!\n\nClick 'New Game' to play again!");
                    disableColumnButtons();
                }
                else {
                    currentPlayer = (currentPlayer == 'R') ? 'Y' : 'R';
                    updateStatus();
                }

                boardPanel.repaint();
                return;
            }
        }
    }

    private void makeComputerMove() {
        if (gameOver || currentPlayer != 'Y') {
            return;
        }

        System.out.println("Computer is thinking...");

        int move = -1;

        move = findWinningMove('Y');

        if (move == -1) {
            move = findWinningMove('R');
        }

        if (move == -1) {
            move = findStrategicMove();
        }

        if (move == -1) {
            List<Integer> availableColumns = new ArrayList<Integer>();
            for (int col = 0; col < COLS; col++) {
                if (board[0][col] == ' ') {
                    availableColumns.add(col);
                }
            }
            if (!availableColumns.isEmpty()) {
                move = availableColumns.get(new Random().nextInt(availableColumns.size()));
            }
        }

        if (move != -1) {
            System.out.println("Computer chooses column: " + (move + 1));
            makeMove(move);
        }
    }

    private int findWinningMove(char player) {
        for (int col = 0; col < COLS; col++) {
            int row = findAvailableRow(col);
            if (row != -1) {
                board[row][col] = player;
                boolean wins = checkWin(row, col);
                board[row][col] = ' ';

                if (wins) {
                    return col;
                }
            }
        }
        return -1;
    }

    private int findStrategicMove() {
        int[] preferredOrder = {3, 2, 4, 1, 5, 0, 6};

        for (int col : preferredOrder) {
            if (board[0][col] == ' ') {
                return col;
            }
        }

        return -1;
    }

    private int findAvailableRow(int column) {
        for (int row = ROWS - 1; row >= 0; row--) {
            if (board[row][column] == ' ') {
                return row;
            }
        }
        return -1;
    }

    private boolean checkWin(int row, int col) {
        char player = board[row][col];

        // Check horizontal
        int count = 0;
        for (int c = 0; c < COLS; c++) {
            count = (board[row][c] == player) ? count + 1 : 0;
            if (count >= 4) return true;
        }

        // Check vertical
        count = 0;
        for (int r = 0; r < ROWS; r++) {
            count = (board[r][col] == player) ? count + 1 : 0;
            if (count >= 4) return true;
        }

        // Check diagonal (top-left to bottom-right)
        count = 0;
        for (int d = -3; d <= 3; d++) {
            int r = row + d;
            int c = col + d;
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
                count = (board[r][c] == player) ? count + 1 : 0;
                if (count >= 4) return true;
            } else {
                count = 0;
            }
        }

        // Check diagonal (top-right to bottom-left)
        count = 0;
        for (int d = -3; d <= 3; d++) {
            int r = row + d;
            int c = col - d;
            if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
                count = (board[r][c] == player) ? count + 1 : 0;
                if (count >= 4) return true;
            } else {
                count = 0;
            }
        }

        return false;
    }

    private boolean isBoardFull() {
        for (int col = 0; col < COLS; col++) {
            if (board[0][col] == ' ') {
                return false;
            }
        }
        return true;
    }

    private void updatePlayerIndicators() {
        if (currentPlayer == 'R') {
            player1Indicator.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
            player2Indicator.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        } else {
            player2Indicator.setBorder(BorderFactory.createLineBorder(Color.BLACK, 3));
            player1Indicator.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        }
    }

    private void updateStatus() {
        if (gameOver) return;

        if (currentPlayer == 'R') {
            statusLabel.setText("RED Player's Turn");
            statusLabel.setForeground(Color.RED);
        } else {
            if (vsComputerMode) {
                statusLabel.setText("Computer's Turn (Yellow)");
            } else {
                statusLabel.setText("YELLOW Player's Turn");
            }
            statusLabel.setForeground(Color.YELLOW);
        }
    }

    private void setGameMode(boolean vsComputer) {
        this.vsComputerMode = vsComputer;

        if (vsComputer) {
            vsComputerButton.setBackground(new Color(123, 104, 238));
            vsComputerButton.setForeground(Color.WHITE);
            vsFriendButton.setBackground(new Color(200, 200, 200));
            vsFriendButton.setForeground(Color.DARK_GRAY);
            player2Indicator.setText("COMPUTER (YELLOW)");
        } else {
            vsFriendButton.setBackground(new Color(60, 179, 113));
            vsFriendButton.setForeground(Color.WHITE);
            vsComputerButton.setBackground(new Color(200, 200, 200));
            vsComputerButton.setForeground(Color.DARK_GRAY);
            player2Indicator.setText("PLAYER 2 (YELLOW)");
        }

        startNewGame();
    }

    private void startNewGame() {
        initializeGame();
        enableColumnButtons();
        updateStatus();
        updatePlayerIndicators();
        boardPanel.repaint();

        if (vsComputerMode && currentPlayer == 'Y') {
            Timer timer = new Timer(1500, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    makeComputerMove();
                }
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private void enableColumnButtons() {
        for (int i = 0; i < COLS; i++) {
            columnButtons[i].setEnabled(board[0][i] == ' ');
        }
    }

    private void disableColumnButtons() {
        for (JButton button : columnButtons) {
            button.setEnabled(false);
        }
    }

    private void showMessage(String message) {
        JOptionPane.showMessageDialog(this,
                message,
                "Connect Four",
                JOptionPane.INFORMATION_MESSAGE);
    }

    class BoardPanel extends JPanel {
        public BoardPanel() {
            setPreferredSize(new Dimension(CELL_SIZE * COLS + 20, CELL_SIZE * ROWS + 20));
            setBackground(Color.WHITE);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            int boardWidth = CELL_SIZE * COLS;
            int boardHeight = CELL_SIZE * ROWS;
            int startX = (getWidth() - boardWidth) / 2;
            int startY = (getHeight() - boardHeight) / 2;

            // Draw board background
            g2d.setColor(BOARD_COLOR);
            g2d.fillRect(startX, startY, boardWidth, boardHeight);

            // Draw discs
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    int x = startX + col * CELL_SIZE + 5;
                    int y = startY + row * CELL_SIZE + 5;
                    int discSize = CELL_SIZE - 10;

                    // Draw disc
                    char disc = board[row][col];
                    if (disc == 'R') {
                        g2d.setColor(PLAYER1_COLOR);
                        g2d.fillOval(x, y, discSize, discSize);
                    } else if (disc == 'Y') {
                        g2d.setColor(PLAYER2_COLOR);
                        g2d.fillOval(x, y, discSize, discSize);
                    } else {
                        g2d.setColor(EMPTY_COLOR);
                        g2d.fillOval(x, y, discSize, discSize);
                    }

                    // Draw disc border
                    g2d.setColor(Color.BLACK);
                    g2d.drawOval(x, y, discSize, discSize);

                    // Highlight last move
                    if (row == lastMoveRow && col == lastMoveCol) {
                        g2d.setColor(Color.GREEN);
                        g2d.setStroke(new BasicStroke(3));
                        g2d.drawOval(x - 2, y - 2, discSize + 4, discSize + 4);
                    }
                }
            }

            // Draw column numbers at bottom
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 14));
            for (int col = 0; col < COLS; col++) {
                String num = String.valueOf(col + 1);
                int x = startX + col * CELL_SIZE + CELL_SIZE / 2 - 5;
                int y = startY + ROWS * CELL_SIZE + 18;
                g2d.drawString(num, x, y);
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new ConnectFour();
            }
        });
    }
}