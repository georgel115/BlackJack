import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;

class DisplayPanel extends JPanel {
    private int currency = 1000;
    private BufferedImage background;
    private BufferedImage cardBack;
    private BufferedImage cardFront;
    private BufferedImage currentCard;

//    private final int cardX = 1200;
//    private final int cardY = 275;
//    private final int originalWidth = 150;
//    private final int originalHeight = 220;
//    private int currentWidth = originalWidth;
//   private boolean showingBack = true;
//  private boolean shrinking;
//   private boolean flipping;

    private CardAssets cards = new CardAssets();
    private ArrayList<Card> deck;
    private ArrayList<Card> playerHand = new ArrayList<>();
    private ArrayList<Card> dealerHand = new ArrayList<>();

    private boolean gameOver = false;
    private String resultText = "";
    private int currentBet = 100;
    private ArrayList<Card> splitHand = null;
    private boolean isSplit = false;

    public DisplayPanel() {
        deck = cards.buildDeck();
        try {
            background = ImageIO.read(new File("src/backgrounds/background.png"));
            cardBack = ImageIO.read(new File("src/Cards/black_card_back.png"));
            cardFront = ImageIO.read(new File("src/Cards/ace_of_spades.png"));
            currentCard = cardBack;
        } catch (IOException e) {
            e.printStackTrace();
        }

//        //This part was implemented with the assistance of AI
//        addMouseListener(new java.awt.event.MouseAdapter() {
//            @Override
//            public void mouseClicked(java.awt.event.MouseEvent e) {
//                if (!flipping) {
//                    startFlipAnimation();
//                }
//            }
//        });

        if (deck.size() < 10) {
            deck = cards.buildDeck();
            Collections.shuffle(deck);
        }

        playerHand.add(draw());
        dealerHand.add(draw());
        playerHand.add(draw());
        dealerHand.add(draw());

        addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(java.awt.event.KeyEvent e) {
                if (gameOver && e.getKeyCode() != java.awt.event.KeyEvent.VK_5) return;
                switch (e.getKeyCode()) {
                    case java.awt.event.KeyEvent.VK_1:
                        stand();
                        break;
                    case java.awt.event.KeyEvent.VK_2:
                        hit();
                        break;
                    case java.awt.event.KeyEvent.VK_3:
                        doubleDown();
                        break;
                    case java.awt.event.KeyEvent.VK_4:
                        split();
                        break;
                    case java.awt.event.KeyEvent.VK_5:
                        newRound();
                        break;
                }
                repaint();
            }
        });

        setFocusable(true);
        SwingUtilities.invokeLater(() -> requestFocusInWindow());
    }

    public Card draw() {
        if (deck.isEmpty()) {
            deck = cards.buildDeck();
            Collections.shuffle(deck);
        }
        return deck.remove(deck.size() - 1);
    }

    private int handValue(ArrayList<Card> hand) {
        int total = 0;
        int aces = 0;
        for (Card c : hand) {
            total += c.value;
            if (c.value == 11) aces++;
        }
        while (total > 21 && aces > 0) {
            total -= 10;
            aces--;
        }
        return total;
    }

//    // the startFlipAnimation method was developed with the assistance of AI (not fully)
//    private void startFlipAnimation() {
//        flipping = true;
//        shrinking = true;
//        Timer timer = new Timer(10, null);
//        timer.addActionListener(e -> {
//            if (shrinking) {
//                currentWidth -= 8;
//                if (currentWidth <= 0) {
//                    currentWidth = 0;
//                    showingBack = !showingBack;
//                    if (showingBack) {
//                        currentCard = cardBack;
//                    } else {
//                        currentCard = cardFront;
//                    }
//                    shrinking = false;
//                }
//            } else {
//                currentWidth += 8;
//                if (currentWidth >= originalWidth) {
//                    currentWidth = originalWidth;
//                    flipping = false;
//                    timer.stop();
//                }
//            }
//            repaint();
//        });
//        timer.start();
//    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (background != null) {
            g.drawImage(background, 0, 0, getWidth(), getHeight(), null);
        }

        g.setFont(new Font("Times New Roman", Font.BOLD, 30));
        g.setColor(Color.WHITE);
        g.drawString("DEALER", 675, 50);
        g.drawString("PLAYER", 675, 780);
        g.drawString("CURRENCY: " + currency, 50, 385);

//        if (currentCard != null) {
//            Graphics2D g2 = (Graphics2D) g.create();
//            double scaleX =
//                    (double) currentWidth / originalWidth;
//            g2.translate(cardX + originalWidth / 2.0, cardY);
//            g2.scale(scaleX, 1.0);
//            g2.drawImage(currentCard, -originalWidth / 2, 0, originalWidth, originalHeight, null);
//            g2.dispose();
//        }

        for (int i = 0; i < playerHand.size(); i++) {
            g.drawImage(playerHand.get(i).image, 500 + i * 120, 575, 100, 140, null);
        }
        for (int i = 0; i < dealerHand.size(); i++) {
            if (i == 0 && !gameOver) {
                g.drawImage(cardBack, 500 + i * 120, 100, 100, 140, null);
            } else {
                g.drawImage(dealerHand.get(i).image, 500 + i * 120, 100, 100, 140, null);
            }
        }

        g.setFont(new Font("Times New Roman", Font.BOLD, 40));
        g.setColor(Color.WHITE);
        g.drawString(resultText, 700, 500);
    }

    public void hit() {
        playerHand.add(draw());
        if (handValue(playerHand) > 21) {
            gameOver = true;
            resultText = "BUST";
        }
        repaint();
    }

    private void stand() {
        dealerPlay();
        settleGame();
    }

    private void dealerPlay() {
        while (handValue(dealerHand) < 17) {
            dealerHand.add(draw());
        }
    }

    private void doubleDown() {
        currency -= currentBet;
        currentBet *= 2;
        playerHand.add(draw());
        if (handValue(playerHand) > 21) {
            gameOver = true;
            resultText = "PLAYER BUSTS";
            settleGame();
        } else {
            stand();
        }
    }

    private void split() {
        if (playerHand.size() != 2) return;
        if (playerHand.get(0).value != playerHand.get(1).value) return;
        splitHand = new ArrayList<>();
        splitHand.add(playerHand.remove(1));
        playerHand.add(draw());
        splitHand.add(draw());
        isSplit = true;
    }

    private void askForBet() {
        String input = JOptionPane.showInputDialog(
                this,
                "You have $" + currency + ". Enter your bet:"
        );
        try {
            int bet = Integer.parseInt(input);
            if (bet <= 0) {
                bet = 100; // default fallback
            }
            if (bet > currency) {
                bet = currency; // cap bet at available money
            }
            currentBet = bet;
            currency -= currentBet;
        } catch (Exception e) {
            currentBet = 100;
            currency -= currentBet;
        }
    }

    private void newRound() {
        gameOver = false;
        resultText = "";

        playerHand.clear();
        dealerHand.clear();
        splitHand = null;
        isSplit = false;

        askForBet(); // <-- ADD THIS LINE

        if (deck == null || deck.size() < 10) {
            deck = cards.buildDeck();
            Collections.shuffle(deck);
        }

        playerHand.add(draw());
        dealerHand.add(draw());
        playerHand.add(draw());
        dealerHand.add(draw());
    }

    private void settleGame() {
        int player = handValue(playerHand);
        int dealer = handValue(dealerHand);
        if (player > 21) {
            resultText = "PLAYER LOSES";
            currentBet = 0;
        } else if (dealer > 21) {
            resultText = "DEALER BUSTS - PLAYER WINS";
            currency += currentBet * 2;
        } else if (player > dealer) {
            resultText = "PLAYER WINS";
            currency += currentBet * 2;
        } else if (player < dealer) {
            resultText = "PLAYER LOSES";
            currentBet = 0;
        } else {
            resultText = "PUSH";
            currency += currentBet; // give back bet
        }
        gameOver = true;
    }
}

class Deck {
    public ArrayList<Card> cards = new ArrayList<>();
    public void add(Card c) {
        cards.add(c);
    }
    public void shuffle() {
        Collections.shuffle(cards);
    }
    public Card drawCard() {
        if(cards.isEmpty()) {
            return null;
        }
        return cards.remove(0);
    }
    public int size() {
        return cards.size();
    }
}

class Card {
        public String name;
        public int value;
        public BufferedImage image;

        public Card(String name, int value, BufferedImage image) {
            this.name = name;
            this.value = value;
            this.image = image;
        }
}

class CardAssets {
    public BufferedImage Spades_A;
    public BufferedImage Spades_2;
    public BufferedImage Spades_3;
    public BufferedImage Spades_4;
    public BufferedImage Spades_5;
    public BufferedImage Spades_6;
    public BufferedImage Spades_7;
    public BufferedImage Spades_8;
    public BufferedImage Spades_9;
    public BufferedImage Spades_10;
    public BufferedImage Spades_J;
    public BufferedImage Spades_Q;
    public BufferedImage Spades_K;
    public BufferedImage Hearts_A;
    public BufferedImage Hearts_2;
    public BufferedImage Hearts_3;
    public BufferedImage Hearts_4;
    public BufferedImage Hearts_5;
    public BufferedImage Hearts_6;
    public BufferedImage Hearts_7;
    public BufferedImage Hearts_8;
    public BufferedImage Hearts_9;
    public BufferedImage Hearts_10;
    public BufferedImage Hearts_J;
    public BufferedImage Hearts_Q;
    public BufferedImage Hearts_K;
    public BufferedImage Clubs_A;
    public BufferedImage Clubs_2;
    public BufferedImage Clubs_3;
    public BufferedImage Clubs_4;
    public BufferedImage Clubs_5;
    public BufferedImage Clubs_6;
    public BufferedImage Clubs_7;
    public BufferedImage Clubs_8;
    public BufferedImage Clubs_9;
    public BufferedImage Clubs_10;
    public BufferedImage Clubs_J;
    public BufferedImage Clubs_Q;
    public BufferedImage Clubs_K;
    public BufferedImage Diamonds_A;
    public BufferedImage Diamonds_2;
    public BufferedImage Diamonds_3;
    public BufferedImage Diamonds_4;
    public BufferedImage Diamonds_5;
    public BufferedImage Diamonds_6;
    public BufferedImage Diamonds_7;
    public BufferedImage Diamonds_8;
    public BufferedImage Diamonds_9;
    public BufferedImage Diamonds_10;
    public BufferedImage Diamonds_J;
    public BufferedImage Diamonds_Q;
    public BufferedImage Diamonds_K;

    public CardAssets() {
        try {
            Spades_2 = ImageIO.read(new File("src/Cards/2_of_spades.png"));
            Hearts_2 = ImageIO.read(new File("src/Cards/2_of_hearts.png"));
            Clubs_2 = ImageIO.read(new File("src/Cards/2_of_clubs.png"));
            Diamonds_2 = ImageIO.read(new File("src/Cards/2_of_diamonds.png"));
            Spades_3 = ImageIO.read(new File("src/Cards/3_of_spades.png"));
            Hearts_3 = ImageIO.read(new File("src/Cards/3_of_hearts.png"));
            Clubs_3 = ImageIO.read(new File("src/Cards/3_of_clubs.png"));
            Diamonds_3 = ImageIO.read(new File("src/Cards/3_of_diamonds.png"));
            Spades_4 = ImageIO.read(new File("src/Cards/4_of_spades.png"));
            Hearts_4 = ImageIO.read(new File("src/Cards/4_of_hearts.png"));
            Clubs_4 = ImageIO.read(new File("src/Cards/4_of_clubs.png"));
            Diamonds_4 = ImageIO.read(new File("src/Cards/4_of_diamonds.png"));
            Spades_5 = ImageIO.read(new File("src/Cards/5_of_spades.png"));
            Hearts_5 = ImageIO.read(new File("src/Cards/5_of_hearts.png"));
            Clubs_5 = ImageIO.read(new File("src/Cards/5_of_clubs.png"));
            Diamonds_5 = ImageIO.read(new File("src/Cards/5_of_diamonds.png"));
            Spades_6 = ImageIO.read(new File("src/Cards/6_of_spades.png"));
            Hearts_6 = ImageIO.read(new File("src/Cards/6_of_hearts.png"));
            Clubs_6 = ImageIO.read(new File("src/Cards/6_of_clubs.png"));
            Diamonds_6 = ImageIO.read(new File("src/Cards/6_of_diamonds.png"));
            Spades_7 = ImageIO.read(new File("src/Cards/7_of_spades.png"));
            Hearts_7 = ImageIO.read(new File("src/Cards/7_of_hearts.png"));
            Clubs_7 = ImageIO.read(new File("src/Cards/7_of_clubs.png"));
            Diamonds_7 = ImageIO.read(new File("src/Cards/7_of_diamonds.png"));
            Spades_8 = ImageIO.read(new File("src/Cards/8_of_spades.png"));
            Hearts_8 = ImageIO.read(new File("src/Cards/8_of_hearts.png"));
            Clubs_8 = ImageIO.read(new File("src/Cards/8_of_clubs.png"));
            Diamonds_8 = ImageIO.read(new File("src/Cards/8_of_diamonds.png"));
            Spades_9 = ImageIO.read(new File("src/Cards/9_of_spades.png"));
            Hearts_9 = ImageIO.read(new File("src/Cards/9_of_hearts.png"));
            Clubs_9 = ImageIO.read(new File("src/Cards/9_of_clubs.png"));
            Diamonds_9 = ImageIO.read(new File("src/Cards/9_of_diamonds.png"));
            Spades_10 = ImageIO.read(new File("src/Cards/10_of_spades.png"));
            Hearts_10 = ImageIO.read(new File("src/Cards/10_of_hearts.png"));
            Clubs_10 = ImageIO.read(new File("src/Cards/10_of_clubs.png"));
            Diamonds_10 = ImageIO.read(new File("src/Cards/10_of_diamonds.png"));
            Spades_J = ImageIO.read(new File("src/Cards/jack_of_spades2.png"));
            Hearts_J = ImageIO.read(new File("src/Cards/jack_of_hearts2.png"));
            Clubs_J = ImageIO.read(new File("src/Cards/jack_of_clubs2.png"));
            Diamonds_J = ImageIO.read(new File("src/Cards/jack_of_diamonds2.png"));
            Spades_Q = ImageIO.read(new File("src/Cards/queen_of_spades2.png"));
            Hearts_Q = ImageIO.read(new File("src/Cards/queen_of_hearts2.png"));
            Clubs_Q = ImageIO.read(new File("src/Cards/queen_of_clubs2.png"));
            Diamonds_Q = ImageIO.read(new File("src/Cards/queen_of_diamonds2.png"));
            Spades_K = ImageIO.read(new File("src/Cards/king_of_spades2.png"));
            Hearts_K = ImageIO.read(new File("src/Cards/king_of_hearts2.png"));
            Clubs_K = ImageIO.read(new File("src/Cards/king_of_clubs2.png"));
            Diamonds_K = ImageIO.read(new File("src/Cards/king_of_diamonds2.png"));
            Spades_A = ImageIO.read(new File("src/Cards/ace_of_spades.png"));
            Hearts_A = ImageIO.read(new File("src/Cards/ace_of_hearts.png"));
            Clubs_A = ImageIO.read(new File("src/Cards/ace_of_clubs.png"));
            Diamonds_A = ImageIO.read(new File("src/Cards/ace_of_diamonds.png"));
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    public ArrayList<Card> buildDeck() {
        ArrayList<Card> deck = new ArrayList<>();
        deck.add(new Card("Spades A", 11, Spades_A));
        deck.add(new Card("Spades 2", 2, Spades_2));
        deck.add(new Card("Spades 3", 3, Spades_3));
        deck.add(new Card("Spades 4", 4, Spades_4));
        deck.add(new Card("Spades 5", 5, Spades_5));
        deck.add(new Card("Spades 6", 6, Spades_6));
        deck.add(new Card("Spades 7", 7, Spades_7));
        deck.add(new Card("Spades 8", 8, Spades_8));
        deck.add(new Card("Spades 9", 9, Spades_9));
        deck.add(new Card("Spades 10", 10, Spades_10));
        deck.add(new Card("Spades J", 10, Spades_J));
        deck.add(new Card("Spades Q", 10, Spades_Q));
        deck.add(new Card("Spades K", 10, Spades_K));
        deck.add(new Card("Hearts A", 11, Hearts_A));
        deck.add(new Card("Hearts 2", 2, Hearts_2));
        deck.add(new Card("Hearts 3", 3, Hearts_3));
        deck.add(new Card("Hearts 4", 4, Hearts_4));
        deck.add(new Card("Hearts 5", 5, Hearts_5));
        deck.add(new Card("Hearts 6", 6, Hearts_6));
        deck.add(new Card("Hearts 7", 7, Hearts_7));
        deck.add(new Card("Hearts 8", 8, Hearts_8));
        deck.add(new Card("Hearts 9", 9, Hearts_9));
        deck.add(new Card("Hearts 10", 10, Hearts_10));
        deck.add(new Card("Hearts J", 10, Hearts_J));
        deck.add(new Card("Hearts Q", 10, Hearts_Q));
        deck.add(new Card("Hearts K", 10, Hearts_K));
        deck.add(new Card("Clubs A", 11, Clubs_A));
        deck.add(new Card("Clubs 2", 2, Clubs_2));
        deck.add(new Card("Clubs 3", 3, Clubs_3));
        deck.add(new Card("Clubs 4", 4, Clubs_4));
        deck.add(new Card("Clubs 5", 5, Clubs_5));
        deck.add(new Card("Clubs 6", 6, Clubs_6));
        deck.add(new Card("Clubs 7", 7, Clubs_7));
        deck.add(new Card("Clubs 8", 8, Clubs_8));
        deck.add(new Card("Clubs 9", 9, Clubs_9));
        deck.add(new Card("Clubs 10", 10, Clubs_10));
        deck.add(new Card("Clubs J", 10, Clubs_J));
        deck.add(new Card("Clubs Q", 10, Clubs_Q));
        deck.add(new Card("Clubs K", 10, Clubs_K));
        deck.add(new Card("Diamonds A", 11, Diamonds_A));
        deck.add(new Card("Diamonds 2", 2, Diamonds_2));
        deck.add(new Card("Diamonds 3", 3, Diamonds_3));
        deck.add(new Card("Diamonds 4", 4, Diamonds_4));
        deck.add(new Card("Diamonds 5", 5, Diamonds_5));
        deck.add(new Card("Diamonds 6", 6, Diamonds_6));
        deck.add(new Card("Diamonds 7", 7, Diamonds_7));
        deck.add(new Card("Diamonds 8", 8, Diamonds_8));
        deck.add(new Card("Diamonds 9", 9, Diamonds_9));
        deck.add(new Card("Diamonds 10", 10, Diamonds_10));
        deck.add(new Card("Diamonds J", 10, Diamonds_J));
        deck.add(new Card("Diamonds Q", 10, Diamonds_Q));
        deck.add(new Card("Diamonds K", 10, Diamonds_K));

        //Collections and "shuffle" was implemented with the suggestion of AI
        Collections.shuffle(deck);
        return deck;
    }
}

public class BlackJack {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Black Jack");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1920, 1080);
            frame.setLocationRelativeTo(null);
            frame.add(new DisplayPanel());
            frame.setVisible(true);
        });
    }
}




