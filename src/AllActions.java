import java.util.ArrayList;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class AllActions {
  public static ArrayList<Card> dealerCards = new ArrayList<Card>();
  public static ArrayList<Card> playerCards = new ArrayList<Card>();
  public static boolean wagerPlaced = false;
  public static int i = 0;

  public static Deck cardDeck = new Deck();

  public AllActions() {
    cardDeck = new Deck();
    cardDeck.mixDeck();
  }
  public static void initiateGame() throws InterruptedException{
    cardDeck.mixDeck();
    GameDisplay.cardHidden = true;
    i = 0;
    Timer timer = new Timer(750, new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (i++ < 4) {
          if (i % 2 == 1) {
            appendCard(dealerCards); // Add to dealer's cards
          } else {
            appendCard(playerCards); // Add to player's cards
          }
          OrderFlow.gameFrame.repaint(); // Repaint UI
        } else {
          ((Timer) e.getSource()).stop();
        }
      }
    });
    timer.start();
  }

  public static boolean evaluateHand(ArrayList<Card> hand) {
    if (hand.equals(playerCards)) {
      if (computeHandSum(hand) > 21) {
        GameDisplay.cardHidden = false;
        OrderFlow.gameFrame.repaint();
        GameDisplay.outcome = 0;
        JOptionPane.showMessageDialog(null, "PLAYER BUSTED! DEALER WINS!");
        OrderFlow.gameReset();
        return true;
      }
      return false;
    } else {
      if (computeHandSum(hand) > 21) {
        GameDisplay.cardHidden = false;
        OrderFlow.gameFrame.repaint();
        GameDisplay.outcome = 1;
        JOptionPane.showMessageDialog(null, "DEALER BUSTED! PLAYER WINS!");
        OrderFlow.gameReset();
        return true;
      }
      return false;
    }
  }

  private static void determineOutcome() {
    if (OrderFlow.currentBet == 0){
      return;
    }
    int dealerSum = computeHandSum(dealerCards);
    int playerSum = computeHandSum(playerCards);

    // Determine the outcome after revealing the card
    if ((dealerSum <= 21) && (playerSum <= 21)) {
      if (playerSum > dealerSum) {
        GameDisplay.outcome = 1;
        JOptionPane.showMessageDialog(null, "PLAYER HAS WON BECAUSE OF A BETTER HAND!");
      } else if (playerSum == dealerSum) {
        GameDisplay.outcome = 2;
        JOptionPane.showMessageDialog(null, "PUSH! Both have the same hand!");
      } else {
        GameDisplay.outcome = 0;
        JOptionPane.showMessageDialog(null, "DEALER HAS WON BECAUSE OF A BETTER HAND!");
      }
    }
    OrderFlow.gameReset();
  }



  public static void appendCard(ArrayList<Card> hand) {
    hand.add(cardDeck.fetchCard(0));
    cardDeck.extractCard(0);
  }

  public static boolean aceInSet(ArrayList<Card> hand) {
    for (Card c : hand) {
      if (c.getValue() == 11) return true;
    }
    return false;
  }

  public static int countAces(ArrayList<Card> hand) {
    int aceTotal = 0;
    for (Card c : hand) {
      if (c.getValue() == 11) {
        aceTotal++;
      }
    }
    return aceTotal;
  }

  public static int sumConsideringAcesHigh(ArrayList<Card> hand) {
    int total = 0;
    for (Card c : hand) {
      total += c.getValue();
    }
    return total;
  }

  public static int computeHandSum(ArrayList<Card> hand) {
    if (aceInSet(hand)) {
      if (sumConsideringAcesHigh(hand) <= 21) {
        return sumConsideringAcesHigh(hand);
      } else {
        for (int i = 0; i < countAces(hand); i++) {
          int adjusted = sumConsideringAcesHigh(hand) - (i + 1) * 10;
          if (adjusted <= 21) {
            return adjusted;
          }
        }
      }
    } else {
      int simpleSum = 0;
      for (Card c : hand) {
        simpleSum += c.getValue();
      }
      return simpleSum;
    }
    return 22; // bust scenario
  }

  public static void exit(){
    JOptionPane.showMessageDialog(null, "You have left the casino with " + OrderFlow.currentBalance + ".");
    System.exit(0);
  }

  public static void hit(){
    if (OrderFlow.currentBet == 0) {
      JOptionPane.showMessageDialog(null, "PLACE A BET FIRST!");
      return;
    }
    appendCard(playerCards);
    evaluateHand(playerCards);
    OrderFlow.gameFrame.repaint();
  }

  public static void doubleDown(){
    if (OrderFlow.currentBet == 0) {
      JOptionPane.showMessageDialog(null, "PLACE A BET FIRST!");
      return;
    }
    OrderFlow.currentBalance -= OrderFlow.currentBet;
    OrderFlow.currentBet += OrderFlow.currentBet;
    appendCard(playerCards);
    evaluateHand(playerCards);
    OrderFlow.gameFrame.repaint();
    // Simulate a stand after doubling down
    stand();
  }

  public static void stand(){
    if (OrderFlow.currentBet == 0) {
      JOptionPane.showMessageDialog(null, "PLACE A BET FIRST!");
      return;
    }

    GameDisplay.cardHidden = false;
    OrderFlow.gameFrame.repaint();

    // Use a timer to deal dealer cards with a delay
    Timer dealerDrawTimer = new Timer(1000, new ActionListener() {
      @Override
      public void actionPerformed(ActionEvent e) {
        if (computeHandSum(dealerCards) < 17) {
          appendCard(dealerCards);
          if (evaluateHand(dealerCards)) {
            OrderFlow.gameFrame.repaint();
            ((Timer) e.getSource()).stop();
            determineOutcome();
          }
          OrderFlow.gameFrame.repaint();
        } else {
          ((Timer) e.getSource()).stop();
          determineOutcome();
        }
      }
    });
    dealerDrawTimer.start();
  }

  public static void mousePressed(int clickX, int clickY){
    if (clickX >= 50 && clickX <= 200 && clickY >= 300 && clickY <= 450) {
      AllActions.wagerPlaced = true;
      int maxBet = OrderFlow.currentBalance;
      if (maxBet <= 0) {
         JOptionPane.showMessageDialog(null, "You have no money left!");
         return;
      }
      JPanel panel = new JPanel();
      panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

      JSlider slider = new JSlider(JSlider.HORIZONTAL, 1, maxBet, 1);
      slider.setMajorTickSpacing(Math.max(1, maxBet / 5));
      slider.setPaintTicks(true);
      slider.setPaintLabels(true);

      JTextField valueField = new JTextField(String.valueOf(slider.getValue()), 10);
      
      slider.addChangeListener(new ChangeListener() {
          public void stateChanged(ChangeEvent e) {
              valueField.setText(String.valueOf(slider.getValue()));
          }
      });

      valueField.addKeyListener(new KeyAdapter() {
          public void keyReleased(KeyEvent evt) {
              try {
                  String text = valueField.getText();
                  if (!text.isEmpty()) {
                      int val = Integer.parseInt(text);
                      if (val >= 1 && val <= maxBet) {
                          slider.setValue(val);
                      }
                  }
              } catch (NumberFormatException e) {
              }
          }
      });

      panel.add(new JLabel("Select your bet amount:"));
      panel.add(slider);
      panel.add(valueField);

      int result = JOptionPane.showConfirmDialog(null, panel, "Place Your Bet", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

      if (result == JOptionPane.OK_OPTION) {
          try {
              int val = Integer.parseInt(valueField.getText());
              if (val < 1) val = 1;
              if (val > maxBet) val = maxBet;
              
              OrderFlow.currentBet = val;
              OrderFlow.currentBalance -= val;
              try {
                AllActions.initiateGame(); 
              } catch (Exception ex) {
                throw new RuntimeException(ex);
              }
          } catch (NumberFormatException e) {
               JOptionPane.showMessageDialog(null, "Invalid bet amount.");
          }
      }
    }
  }

}