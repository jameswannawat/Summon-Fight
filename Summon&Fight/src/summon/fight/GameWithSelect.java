package summon.fight;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.border.TitledBorder;

class CharacterData {
    String name;
    String ability;
    String element;
    int hp;
    int atk;
    ImageIcon sprite;
    int maxHp;

    public CharacterData(String name, String ability, String element, int hp, int atk, String spritePath) {
        this.name = name;
        this.ability = ability;
        this.element = element;
        this.hp = hp;
        this.maxHp = hp;
        this.atk = atk;
        this.sprite = (spritePath != null) ? new ImageIcon(spritePath) : new ImageIcon();
    }
}

public class GameWithSelect extends JFrame {
    private enum TurnState { PLAYER_ATTACK, BOT_DEFEND_WAIT, BOT_ATTACK, PLAYER_DEFEND_WAIT }
    private TurnState turnState = TurnState.PLAYER_ATTACK;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JLabel spriteLabel;
    private JLabel nameLabel, abilityLabel, elementLabel, hpLabel, atkLabel;
    private DefaultListModel<String> teamListModel;
    private CharacterData currentChar;
    private ArrayList<CharacterData> characters;
    private ArrayList<CharacterData> playerTeam = new ArrayList<>();
    private CharacterData playerCurrent;
    private ArrayList<CharacterData> botTeam = new ArrayList<>();
    private CharacterData botCurrent;
    private JProgressBar playerHPBar, botHPBar;
    private JLabel playerNameLabel, botNameLabel, resultLabel;
    private Timer motionTimer;
    private int motionDirection = 1;
    private int motionOffset = 0;
    private JLabel playerSpriteLabel, botSpriteLabel;
    private JPanel bottomPanel;
    private JButton[] actionButtons = new JButton[4];
    private int playerMaxHP, botMaxHP;
    private String playerLastAction = "";
    private String playerDefenseChoice = "";
    private String botDefenseChoice = "";
    private boolean switchingInProgress = false;
    private CharacterData choosePanelSelected = null;

    private int currentStage = 1;
    private final int MAX_STAGE = 4;
    private final String[] stageBackgrounds = {
            "sprites/Forest.png",
            "sprites/Volcano.jpg",
            "sprites/Hell.jpg",
            "sprites/Heaven.jpg"
    };
    private Image stageBgImage = null;

    public GameWithSelect() {
        setTitle("Project");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        JPanel startMenu = createStartMenu();
        JPanel selectMenu = createSelectMenu();
        JPanel choosePanel = createChoosePanel();
        JPanel gamePanel = createGamePanel();
        mainPanel.add(startMenu, "StartMenu");
        mainPanel.add(selectMenu, "SelectMenu");
        mainPanel.add(choosePanel, "ChoosePanel");
        mainPanel.add(gamePanel, "GamePanel");
        mainPanel.add(createStartMenu("You Win!"), "WinPanel");
        mainPanel.add(createStartMenu("You Lose!"), "LosePanel");
        add(mainPanel);
        updateStageBackground();
        cardLayout.show(mainPanel, "StartMenu");
        setVisible(true);
    }

    private JPanel createStartMenu() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(30, 60, 100));
        JButton startBtn = new JButton(" ▶ Start Game ");
        startBtn.setFont(new Font("Monospaced", Font.BOLD, 28));
        startBtn.setForeground(Color.WHITE);
        startBtn.setBackground(new Color(120, 50, 50));
        startBtn.setFocusPainted(false);
        startBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK, 6), BorderFactory.createLineBorder(new Color(200, 60, 60), 6)));
        startBtn.addActionListener(e -> cardLayout.show(mainPanel, "SelectMenu"));
        panel.add(startBtn);
        return panel;
    }

    private JPanel createStartMenu(String resultText) {
        JPanel endPanel = new JPanel(new BorderLayout());
        endPanel.setBackground(new Color(30, 60, 100));

        JLabel resultLabel = new JLabel(resultText, SwingConstants.CENTER);
        resultLabel.setFont(new Font("Monospaced", Font.BOLD, 48));
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setBorder(BorderFactory.createEmptyBorder(100, 0, 60, 0));
        endPanel.add(resultLabel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new GridBagLayout());
        buttonPanel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);

        Dimension buttonSize = new Dimension(220, 60);

        JButton playAgainBtn = new JButton("Play Again");
        playAgainBtn.setPreferredSize(buttonSize);
        playAgainBtn.setFont(new Font("Monospaced", Font.BOLD, 24));
        playAgainBtn.setBackground(new Color(200, 255, 200));
        playAgainBtn.setForeground(Color.BLACK);
        playAgainBtn.setFocusPainted(false);
        playAgainBtn.setBorder(BorderFactory.createLineBorder(Color.GREEN, 6));

        JButton exitBtn = new JButton("Exit");
        exitBtn.setPreferredSize(buttonSize);
        exitBtn.setFont(new Font("Monospaced", Font.BOLD, 24));
        exitBtn.setBackground(new Color(255, 200, 200));
        exitBtn.setForeground(Color.BLACK);
        exitBtn.setFocusPainted(false);
        exitBtn.setBorder(BorderFactory.createLineBorder(Color.RED, 6));

        gbc.gridx = 0;
        buttonPanel.add(playAgainBtn, gbc);

        gbc.gridx = 1;
        buttonPanel.add(exitBtn, gbc);

        endPanel.add(buttonPanel, BorderLayout.SOUTH);

        playAgainBtn.addActionListener(e -> {
            currentStage = 1;
            playerTeam.clear();
            botTeam.clear();
            playerCurrent = null;
            botCurrent = null;
            choosePanelSelected = null;
            teamListModel.clear();

            if (characters != null) {
                for (CharacterData c : characters) {
                    c.hp = c.maxHp;
                }
            }

            updateStageBackground();
            cardLayout.show(mainPanel, "SelectMenu");

            revalidate();
            repaint();
        });

        exitBtn.addActionListener(e -> System.exit(0));

        return endPanel;
    }

    private JPanel createSelectMenu() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(300, 800));
        leftPanel.setBackground(new Color(216, 224, 240));
        TitledBorder border = BorderFactory.createTitledBorder("Character Info");
        border.setTitleFont(new Font("Monospaced", Font.BOLD, 18));
        border.setTitleColor(Color.BLACK);
        border.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        leftPanel.setBorder(border);
        spriteLabel = new JLabel("", SwingConstants.CENTER);
        spriteLabel.setPreferredSize(new Dimension(200, 200));
        nameLabel = new JLabel(" Name : ");
        abilityLabel = new JLabel(" Ability : ");
        elementLabel = new JLabel(" Element : ");
        hpLabel = new JLabel(" HP : ");
        atkLabel = new JLabel(" ATK : ");
        Font infoFont = new Font("Monospaced", Font.BOLD, 17);
        nameLabel.setFont(infoFont);
        abilityLabel.setFont(infoFont);
        elementLabel.setFont(infoFont);
        hpLabel.setFont(infoFont);
        atkLabel.setFont(infoFont);
        JPanel infoPanel = new JPanel(new GridLayout(5, 1));
        infoPanel.setBackground(new Color(240, 248, 248));
        infoPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        infoPanel.add(nameLabel);
        infoPanel.add(abilityLabel);
        infoPanel.add(elementLabel);
        infoPanel.add(hpLabel);
        infoPanel.add(atkLabel);
        JButton addToTeamBtn = new JButton(" Add to Team ");
        addToTeamBtn.setFont(new Font("Monospaced", Font.BOLD, 17));
        addToTeamBtn.setForeground(Color.WHITE);
        addToTeamBtn.setBackground(new Color(120, 50, 50));
        addToTeamBtn.setFocusPainted(false);
        addToTeamBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK, 6), BorderFactory.createLineBorder(new Color(200, 60, 60), 6)));
        addToTeamBtn.addActionListener(e -> { if (currentChar != null && teamListModel.size() < 3) { String nm = currentChar.name; if (!teamListModel.contains(nm)) { teamListModel.addElement(nm); } } });
        JPanel bottomLeft = new JPanel(new BorderLayout());
        bottomLeft.add(addToTeamBtn, BorderLayout.NORTH);
        teamListModel = new DefaultListModel<>();
        JList<String> teamList = new JList<>(teamListModel);
        teamList.setVisibleRowCount(3);
        teamList.setFixedCellHeight(30);
        teamList.setFixedCellWidth(200);
        teamList.setLayoutOrientation(JList.VERTICAL);
        teamList.setBorder(BorderFactory.createTitledBorder("Your Team (max 3)"));
        TitledBorder teamBorder = (TitledBorder) teamList.getBorder();
        teamBorder.setTitleFont(new Font("Monospaced", Font.BOLD, 17));
        teamBorder.setTitleColor(new Color(0, 128, 0));
        teamBorder.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        teamList.setBackground(new Color(240, 248, 248));
        JPanel teamPanel = new JPanel(new BorderLayout());
        teamPanel.add(teamList, BorderLayout.CENTER);
        teamPanel.setPreferredSize(new Dimension(220, 3*40 + 30));
        bottomLeft.add(teamPanel, BorderLayout.CENTER);
        leftPanel.add(spriteLabel, BorderLayout.NORTH);
        leftPanel.add(infoPanel, BorderLayout.CENTER);
        leftPanel.add(bottomLeft, BorderLayout.SOUTH);
        panel.add(leftPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        JPanel gridPanel = new JPanel(new GridLayout(3, 5, 5, 5));
        TitledBorder gridBorder = BorderFactory.createTitledBorder("Choose Your Characters");
        gridBorder.setTitleFont(new Font("Monospaced", Font.BOLD, 18));
        gridBorder.setTitleColor(Color.BLACK);
        gridPanel.setBorder(gridBorder);
        gridPanel.setBackground(new Color(154, 154, 154));
        gridBorder.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        characters = new ArrayList<>();
        characters.add(new CharacterData("Articuno", "Pressure", "Ice/Flying", 90, 85, "sprites/articuno.png"));
        characters.add(new CharacterData("Charizard", "Blaze", "Fire/Flying", 78, 100, "sprites/charizard.png"));
        characters.add(new CharacterData("Eternatus", "Pressure", "Poison/Dragon", 140, 95, "sprites/eternatus.png"));
        characters.add(new CharacterData("Giratina-Origin", "Levitate", "Ghost/Dragon", 150, 120, "sprites/giratina-origin.png"));
        characters.add(new CharacterData("Kyurem-Black", "Teravolt", "Ice/Dragon", 125, 170, "sprites/kyurem-black.png"));
        characters.add(new CharacterData("Kyurem-White", "Turboblaze", "Ice/Dragon", 125, 170, "sprites/kyurem-white.png"));
        characters.add(new CharacterData("Lugia", "Pressure", "Psychic/Flying", 106, 90, "sprites/lugia.png"));
        characters.add(new CharacterData("Lunala", "Shadow Shield", "Psychic/Ghost", 137, 113, "sprites/lunala.png"));
        characters.add(new CharacterData("Galarian-Moltres", "Berserk", "Dark/Flying", 90, 125, "sprites/moltres-galarian.png"));
        characters.add(new CharacterData("Rayquaza", "Air Lock", "Dragon/Flying", 105, 150, "sprites/rayquaza.png"));
        characters.add(new CharacterData("Dusk Mane Necrozma", "Prism Armor", "Psychic/Steel", 97, 157, "sprites/necrozma-dusk-mane.png"));
        characters.add(new CharacterData("Yveltal", "Dark Aura", "Dark/Flying", 126, 131, "sprites/yveltal.png"));
        characters.add(new CharacterData("Ultra Necrozma", "Neuroforce", "Psychic/Dragon", 97, 167, "sprites/necrozma-ultra.png"));
        characters.add(new CharacterData("Zapdos", "Pressure", "Electric/Flying", 90, 90, "sprites/zapdos.png"));
        characters.add(new CharacterData("Urshifu", "Unseen Fist", "Fighting/Water", 100, 130, "sprites/urshifu-rapid-strike-gmax.png"));
        for (CharacterData c : characters) {
            JButton btn = new JButton();
            btn.setIcon(new ImageIcon(c.sprite.getImage().getScaledInstance(64,64, Image.SCALE_SMOOTH)));
            btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
            btn.setBackground(new Color(190 , 190, 190));
            btn.addActionListener(e -> showCharacterInfo(c));
            gridPanel.add(btn);
        }
        JScrollPane scroll = new JScrollPane(gridPanel);
        rightPanel.add(scroll, BorderLayout.CENTER);
        JButton startBtn = new JButton(" ▶ Play ");
        startBtn.setFont(new Font("Monospaced", Font.BOLD, 24));
        startBtn.setBackground(new Color(90, 40, 40));
        startBtn.setForeground(Color.WHITE);
        startBtn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.BLACK, 6), BorderFactory.createLineBorder(new Color(200, 60, 60), 6)));
        startBtn.addActionListener(e -> { if (teamListModel.size() == 3) {
            currentStage = 1;
            updateStageBackground();

            cardLayout.show(mainPanel, "ChoosePanel");
        }});
        rightPanel.add(startBtn, BorderLayout.SOUTH);
        panel.add(rightPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createChoosePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(220, 220, 220));

        JPanel leftPanel = new JPanel(null);
        leftPanel.setPreferredSize(new Dimension(300, 400));
        leftPanel.setBackground(new Color(216, 224, 240));
        JLabel previewLabel = new JLabel();
        previewLabel.setBounds(60, 50, 180, 180);
        leftPanel.add(previewLabel);

        Timer[] motionTimer = new Timer[1];
        int[] motionOffset = {0};
        int[] motionDirection = {1};

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(50, 0, 50, 0));
        rightPanel.setBackground(new Color(240, 248, 248));
        rightPanel.setPreferredSize(new Dimension(200, 400));
        rightPanel.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        panel.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                rightPanel.removeAll();
                for (int i = 0; i < teamListModel.size(); i++) {
                    String teamName = teamListModel.getElementAt(i);
                    CharacterData c = null;
                    for (CharacterData ch : characters) {
                        if (ch.name.equals(teamName)) {
                            c = ch;
                            break;
                        }
                    }
                    if (c != null) {
                        JButton btn = new JButton(c.name + " (HP: " + c.hp + ", ATK: " + c.atk + ")");
                        btn.setFont(new Font("Monospaced", Font.BOLD, 18));
                        btn.setForeground(Color.WHITE);
                        btn.setFocusPainted(false);
                        btn.setBackground(new Color(17, 94, 130));
                        btn.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(new Color(72, 248, 240), 4),
                                BorderFactory.createLineBorder(new Color(10, 60, 91), 4)));
                        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
                        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                        btn.setMinimumSize(new Dimension(0, 50));
                        rightPanel.add(Box.createVerticalStrut(65));
                        rightPanel.add(btn);
                        CharacterData finalC = c;
                        btn.addActionListener(ev -> {
                            previewLabel.setIcon(new ImageIcon(finalC.sprite.getImage().getScaledInstance(
                                    previewLabel.getWidth(), previewLabel.getHeight(), Image.SCALE_SMOOTH)));

                            choosePanelSelected = finalC;

                            if (motionTimer[0] != null) motionTimer[0].stop();
                            motionOffset[0] = 0;
                            motionDirection[0] = 1;
                            motionTimer[0] = new Timer(100, new ActionListener() {
                                public void actionPerformed(ActionEvent e1) {
                                    motionOffset[0] += motionDirection[0] * 2;
                                    if (motionOffset[0] > 10 || motionOffset[0] < -10) motionDirection[0] *= -1;
                                    previewLabel.setLocation(previewLabel.getX(), 50 + motionOffset[0]);
                                }
                            });
                            motionTimer[0].start();
                        });
                    }
                }
                rightPanel.revalidate();
                rightPanel.repaint();
            }
        });

        JButton startBtn = new JButton(" Choose ");
        startBtn.setFont(new Font("Monospaced", Font.BOLD, 22));
        startBtn.setBackground(new Color(90, 40, 40));
        startBtn.setForeground(Color.WHITE);
        startBtn.setFocusPainted(false);
        startBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK, 6),
                BorderFactory.createLineBorder(new Color(200, 60, 60), 6)
        ));
        startBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        startBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        startBtn.setMinimumSize(new Dimension(0, 60));
        startBtn.addActionListener(e -> {
            playerTeam.clear();
            for (int i = 0; i < teamListModel.size(); i++) {
                String teamName = teamListModel.getElementAt(i);
                for (CharacterData c : characters) {
                    if (c.name.equals(teamName)) {
                        playerTeam.add(c);
                        break;
                    }
                }
            }

            if (choosePanelSelected != null && playerTeam.contains(choosePanelSelected)) {
                playerCurrent = choosePanelSelected;
            } else if (!playerTeam.isEmpty()) {
                playerCurrent = playerTeam.get(0);
            }

            generateBotTeamWithHPBonus();
            if (!botTeam.isEmpty()) botCurrent = botTeam.get(0);

            updateGamePanelWithPlayerAndBot();

            resultLabel.setText("Battle Start!");
            cardLayout.show(mainPanel, "GamePanel");

            Timer t = new Timer(1000, ev -> {
                resultLabel.setText("Your turn!");
                turnState = TurnState.PLAYER_ATTACK;
                setupActionButtons();
            });
            t.setRepeats(false);
            t.start();
        });

        JPanel bottomPanel = new JPanel();
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.X_AXIS));
        bottomPanel.setBackground(new Color(220, 220, 220));
        bottomPanel.add(startBtn);

        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(rightPanel, BorderLayout.CENTER);
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createGamePanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (stageBgImage != null) {
                    g.drawImage(stageBgImage, 0, 0, getWidth(), getHeight(), this);
                }
            }
        };

        JPanel upperPanel = new JPanel(null);
        upperPanel.setPreferredSize(new Dimension(900, 90));
        upperPanel.setOpaque(false);
        playerNameLabel = new JLabel("Player: (Your Monster)");
        playerNameLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        playerNameLabel.setForeground(Color.WHITE);
        playerNameLabel.setBounds(10, 5, 300, 25);
        upperPanel.add(playerNameLabel);

        playerHPBar = new JProgressBar(0, 100);
        playerHPBar.setValue(100);
        playerHPBar.setForeground(new Color(0, 200, 0));
        playerHPBar.setBackground(new Color(60, 60, 60));
        playerHPBar.setBounds(5, 35, 400, 40);
        playerHPBar.setStringPainted(true);
        playerHPBar.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        upperPanel.add(playerHPBar);

        botNameLabel = new JLabel("Enemy: (Bot Monster)");
        botNameLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        botNameLabel.setForeground(Color.WHITE);
        botNameLabel.setBounds(525, 0, 400, 40);
        upperPanel.add(botNameLabel);

        botHPBar = new JProgressBar(0, 100);
        botHPBar.setValue(100);
        botHPBar.setForeground(new Color(200, 0, 0));
        botHPBar.setBackground(new Color(60, 60, 60));
        botHPBar.setBounds(480, 35, 400, 40);
        botHPBar.setStringPainted(true);
        botHPBar.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        upperPanel.add(botHPBar);

        panel.add(upperPanel, BorderLayout.NORTH);

        JPanel spritesPanel = new JPanel(null);
        spritesPanel.setOpaque(false);
        playerSpriteLabel = new JLabel();
        playerSpriteLabel.setBounds(190, 90, 200, 200);
        spritesPanel.add(playerSpriteLabel);
        botSpriteLabel = new JLabel();
        botSpriteLabel.setBounds(425, 90, 200, 200);
        spritesPanel.add(botSpriteLabel);
        resultLabel = new JLabel("Battle Start!", SwingConstants.CENTER);
        resultLabel.setFont(new Font("Monospaced", Font.BOLD, 18));
        resultLabel.setForeground(Color.YELLOW);
        resultLabel.setBounds(200, 5, 500, 120);
        spritesPanel.add(resultLabel);
        panel.add(spritesPanel, BorderLayout.CENTER);

        bottomPanel = new JPanel(new GridLayout(2, 2, 0, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setPreferredSize(new Dimension(900, 125));
        bottomPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4));
        String[] initialActions = {"Attack", "Strike", "Magic", "Switch"};
        actionButtons = new JButton[4];
        for (int i = 0; i < 4; i++) {
            JButton btn = new JButton(initialActions[i]);
            btn.setFont(new Font("Monospaced", Font.BOLD, 24));
            btn.setBackground(new Color(240, 160, 160));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createLineBorder(Color.BLACK, 4));
            int idx = i;
            btn.addActionListener(e -> handleAction(idx));
            bottomPanel.add(btn);
            actionButtons[i] = btn;
        }
        panel.add(bottomPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void setBattleMessage(String message) {
        resultLabel.setText("<html>" + message.replaceAll("\n", "<br>") + "</html>");
    }

    private void handleAction(int idx) {
        if (playerCurrent == null || botCurrent == null) return;
        String action = actionButtons[idx].getText();

        if (turnState == TurnState.PLAYER_ATTACK) {
            switch (action) {
                case "Attack", "Strike", "Magic" -> {
                    playerLastAction = action;
                    botDefenseChoice = botRandomDefend();
                    String result = calculateResult(playerLastAction, botDefenseChoice, true);
                    setBattleMessage(result + "");

                    Timer t = new Timer(1000, ev -> {
                        turnState = TurnState.PLAYER_DEFEND_WAIT;
                        botTurn();
                    });
                    t.setRepeats(false);
                    t.start();
                }
                case "Switch" -> switchPlayerCharacter();
            }
        } else if (turnState == TurnState.PLAYER_DEFEND_WAIT) {
            playerDefenseChoice = action;
            String botAttack = botRandomAttack();
            String result = calculateResult(botAttack, playerDefenseChoice, false);
            setBattleMessage(result + "");

            Timer t = new Timer(1000, ev -> {
                turnState = TurnState.PLAYER_ATTACK;
                setupActionButtons();
                setBattleMessage("Your turn!");
            });
            t.setRepeats(false);
            t.start();
        }
    }

    private void showCharacterInfo(CharacterData c) {
        currentChar = c;
        spriteLabel.setIcon(new ImageIcon(c.sprite.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH)));
        nameLabel.setText(" Name : " + c.name);
        abilityLabel.setText(" Ability : " + c.ability);
        elementLabel.setText(" Element : " + c.element);
        hpLabel.setText(" HP : " + c.hp);
        atkLabel.setText(" ATK : " + c.atk);
        if (motionTimer != null) motionTimer.stop();
        motionOffset = 0;
        motionDirection = 1;
        motionTimer = new Timer(100, e -> {
            motionOffset += motionDirection * 2;
            if (motionOffset > 5 || motionOffset < -5) motionDirection *= -1;
            spriteLabel.setLocation(spriteLabel.getX(), 10 + motionOffset);
        });
        motionTimer.start();
    }

    private void generateBotTeam() {
        botTeam.clear();
        ArrayList<CharacterData> pool = new ArrayList<>(characters);
        pool.removeAll(playerTeam);
        for (int i = 0; i < 3 && !pool.isEmpty(); i++) {
            int idx = (int) (Math.random() * pool.size());
            botTeam.add(pool.get(idx));
            pool.remove(idx);
        }
        if (!botTeam.isEmpty()) botCurrent = botTeam.get(0);
    }

    private void generateBotTeamWithHPBonus() {
        botTeam.clear();
        ArrayList<CharacterData> pool = new ArrayList<>(characters);
        pool.removeAll(playerTeam);
        for (int i = 0; i < 3 && !pool.isEmpty(); i++) {
            int idx = (int) (Math.random() * pool.size());
            CharacterData base = pool.get(idx);
            int boostedHp = (int) Math.round(base.maxHp * (1.0 + 0.2 * (currentStage - 1)));
            CharacterData copy = new CharacterData(base.name, base.ability, base.element, boostedHp, base.atk, null);
            copy.sprite = base.sprite;
            copy.maxHp = boostedHp;
            copy.hp = boostedHp;
            botTeam.add(copy);
            pool.remove(idx);
        }
        if (!botTeam.isEmpty()) botCurrent = botTeam.get(0);
    }

    private void updateGamePanelWithPlayerAndBot() {
        if (playerCurrent != null) {
            playerNameLabel.setText("Player: " + playerCurrent.name);
            playerHPBar.setMaximum(playerCurrent.maxHp);
            playerHPBar.setValue(Math.max(0, playerCurrent.hp));
            playerHPBar.setString(Math.max(0, playerCurrent.hp) + " / " + playerCurrent.maxHp);
            playerSpriteLabel.setIcon(new ImageIcon(playerCurrent.sprite.getImage().getScaledInstance(
                    playerSpriteLabel.getWidth(), playerSpriteLabel.getHeight(), Image.SCALE_SMOOTH)));
        }
        if (botCurrent != null) {
            String botText = "Enemy: " + botCurrent.name + " (Lv. " + currentStage + ")";
            botNameLabel.setText(botText);

            FontMetrics fm = botNameLabel.getFontMetrics(botNameLabel.getFont());
            int textWidth = fm.stringWidth(botText);
            int maxWidth = 400;
            int labelWidth = Math.min(textWidth, maxWidth);

            int yPosition = 6;
            botNameLabel.setBounds(885 - labelWidth - 6, yPosition, labelWidth, 25);
            botHPBar.setMaximum(botCurrent.maxHp);
            botHPBar.setValue(Math.max(0, botCurrent.hp));
            botHPBar.setString(Math.max(0, botCurrent.hp) + " / " + botCurrent.maxHp);
            botSpriteLabel.setIcon(new ImageIcon(botCurrent.sprite.getImage().getScaledInstance(
                    botSpriteLabel.getWidth(), botSpriteLabel.getHeight(), Image.SCALE_SMOOTH)));
        }
    }

    private void setupActionButtons() {
        for (int i = 0; i < actionButtons.length; i++) {
            for (ActionListener al : actionButtons[i].getActionListeners())
                actionButtons[i].removeActionListener(al);
        }

        if (turnState == TurnState.PLAYER_ATTACK) {
            String[] actions = {"Attack", "Strike", "Magic", "Switch"};
            for (int i = 0; i < actionButtons.length; i++) {
                actionButtons[i].setText(actions[i]);
                int idx = i;
                actionButtons[i].setEnabled(true);
                actionButtons[i].addActionListener(e -> handleAction(idx));
            }
        } else if (turnState == TurnState.PLAYER_DEFEND_WAIT) {
            setupDefenseButtons();
        } else {
            for (JButton btn : actionButtons) btn.setEnabled(false);
        }
    }

    private void botTurn() {
        if (botCurrent == null || playerCurrent == null) return;
        turnState = TurnState.PLAYER_DEFEND_WAIT;
        setupDefenseButtons();
        resultLabel.setText(botCurrent.name + " is attacking!");
    }

    private void switchPlayerCharacter() {
        if (switchingInProgress) return;
        switchingInProgress = true;

        ArrayList<CharacterData> available = new ArrayList<>();
        for (CharacterData c : playerTeam) {
            if (c.hp > 0 && c != playerCurrent) available.add(c);
        }

        if (available.isEmpty()) {
            setBattleMessage("No available characters to switch!");
            switchingInProgress = false;
            return;
        }

        String[] options = new String[available.size()];
        for (int i = 0; i < available.size(); i++) {
            options[i] = available.get(i).name + " (HP: " + available.get(i).hp + ")";
        }

        String choice = (String) JOptionPane.showInputDialog(
                this,
                "Select a character to switch to:",
                "Switch Character",
                JOptionPane.PLAIN_MESSAGE,
                null,
                options,
                options[0]
        );

        if (choice == null) {
            setBattleMessage("Switch cancelled.");
            Timer t = new Timer(1000, ev -> {
                setBattleMessage("Your turn!");
                setupActionButtons();
                switchingInProgress = false;
            });
            t.setRepeats(false);
            t.start();
            return;
        }

        for (CharacterData c : available) {
            if (choice.contains(c.name)) {
                playerCurrent = c;
                break;
            }
        }

        updateGamePanelWithPlayerAndBot();
        setBattleMessage("Switched to " + playerCurrent.name + "!");

        Timer t = new Timer(1000, ev -> {
            turnState = TurnState.PLAYER_DEFEND_WAIT;
            setupDefenseButtons();
            setBattleMessage(botCurrent.name + " is attacking!");
            switchingInProgress = false;
        });
        t.setRepeats(false);
        t.start();
    }

    private void checkCharacterDeath() {
        if (playerCurrent != null && playerCurrent.hp <= 0) {
            setBattleMessage(playerCurrent.name + " fainted!");
            int aliveCount = 0;
            for (CharacterData c : playerTeam) if (c.hp > 0) aliveCount++;
            if (aliveCount == 0) {
                new Timer(1500, e -> {
                    cardLayout.show(mainPanel, "LosePanel");
                }) {{
                    setRepeats(false);
                    start();
                }};
            } else {
                switchPlayerCharacter();
            }
        }
        if (botCurrent != null && botCurrent.hp <= 0) {
            setBattleMessage(botCurrent.name + " fainted!");
            int aliveCount = 0;
            for (CharacterData c : botTeam) if (c.hp > 0) aliveCount++;
            if (aliveCount == 0) {
                if (currentStage < MAX_STAGE) {
                    new Timer(1500, e -> {
                        currentStage++;
                        for (CharacterData c : playerTeam) {
                            c.hp = c.maxHp;
                        }
                        generateBotTeamWithHPBonus();
                        if (!botTeam.isEmpty()) botCurrent = botTeam.get(0);
                        if (playerCurrent == null || playerCurrent.hp <= 0) {
                            for (CharacterData pc : playerTeam) {
                                if (pc.hp > 0) {
                                    playerCurrent = pc;
                                    break;
                                }
                            }
                        }
                        updateStageBackground();
                        updateGamePanelWithPlayerAndBot();
                        setBattleMessage("Entering Stage " + currentStage + "!");

                        new Timer(1000, e2 -> {
                            setBattleMessage("Your turn!");
                            turnState = TurnState.PLAYER_ATTACK;
                            setupActionButtons();
                        }) {{
                            setRepeats(false);
                            start();
                        }};

                    }) {{
                        setRepeats(false);
                        start();
                    }};
                } else {
                    new Timer(1500, e -> {
                        cardLayout.show(mainPanel, "WinPanel");
                    }) {{
                        setRepeats(false);
                        start();
                    }};
                }
            } else {
                for (CharacterData c : botTeam) {
                    if (c.hp > 0) {
                        botCurrent = c;
                        break;
                    }
                }
                updateGamePanelWithPlayerAndBot();
                new Timer(1000, e -> {
                    setBattleMessage(botCurrent.name + " is attacking!");
                    turnState = TurnState.PLAYER_DEFEND_WAIT;
                    setupActionButtons();
                }) {{ 
                    setRepeats(false); 
                    start(); }};
            }
        }
    }

    private void setupDefenseButtons() {
        String[] defenses = {"Defense", "Counter", "Guard", "------"};
        for (int i = 0; i < actionButtons.length; i++) {
            for (ActionListener al : actionButtons[i].getActionListeners()) {
                actionButtons[i].removeActionListener(al);
            }

            actionButtons[i].setText(defenses[i]);

            if (defenses[i].equals("------")) {
                actionButtons[i].setEnabled(false);
            } else {
                actionButtons[i].setEnabled(true);
                int idx = i;
                actionButtons[i].addActionListener(e -> handleAction(idx));
            }
        }
    }

    private String calculateResult(String action, String defense, boolean playerAttacking) {
        CharacterData attacker = playerAttacking ? playerCurrent : botCurrent;
        CharacterData defender = playerAttacking ? botCurrent : playerCurrent;

        int damage = (int)(attacker.atk * 0.4);
        int counterDamage = (int)(attacker.atk * 0.2);
        String message = "";

        if (playerAttacking) {
            switch (action) {
                case "Attack" -> {
                    switch (defense) {
                        case "Defense" -> message = "You use Attack Bot uses Defense\nNo damage!";
                        case "Counter", "Guard" -> {
                            message = "You use Attack Bot uses " + defense + "\nBot takes " + damage + " damage!";
                            defender.hp -= damage;
                        }
                    }
                }
                case "Strike" -> {
                    switch (defense) {
                        case "Defense", "Guard" -> {
                            message = "You use Strike Bot uses " + defense + "\nBot takes " + damage + " damage!";
                            defender.hp -= damage;
                        }
                        case "Counter" -> {
                            message = "You use Strike Bot uses Counter\nYou take " + counterDamage + " counter damage!";
                            attacker.hp -= counterDamage;
                        }
                    }
                }
                case "Magic" -> {
                    switch (defense) {
                        case "Defense", "Counter" -> {
                            message = "You use Magic Bot uses " + defense + "\nBot takes " + damage + " damage!";
                            defender.hp -= damage;
                        }
                        case "Guard" -> message = "You use Magic Bot uses Guard\nNo damage!";
                    }
                }
            }
        } else {
            switch (defense) {
                case "Defense" -> {
                    switch (action) {
                        case "Attack" -> message = "You use Defense Bot uses Attack\nNo damage!";
                        case "Strike", "Magic" -> {
                            message = "You use Defense Bot uses " + action + "\nYou take " + damage + " damage!";
                            defender.hp -= damage;
                        }
                    }
                }
                case "Counter" -> {
                    switch (action) {
                        case "Strike" -> {
                            message = "You use Counter Bot uses Strike\nBot takes " + counterDamage + " counter damage!";
                            attacker.hp -= counterDamage;
                        }
                        case "Attack", "Magic" -> {
                            message = "You use Counter Bot uses " + action + "\nYou take " + damage + " damage!";
                            defender.hp -= damage;
                        }
                    }
                }
                case "Guard" -> {
                    switch (action) {
                        case "Attack", "Strike" -> {
                            message = "You use Guard Bot uses " + action + "\nYou take " + damage + " damage!";
                            defender.hp -= damage;
                        }
                        case "Magic" -> message = "You use Guard Bot uses Magic\nNo damage!";
                    }
                }
            }
        }

        updateGamePanelWithPlayerAndBot();
        checkCharacterDeath();
        return message;
    }

    private String botRandomAttack() {
        String[] actions = {"Attack", "Strike", "Magic"};
        return actions[(int)(Math.random()*actions.length)];
    }

    private String botRandomDefend() {
        String[] defenses = {"Defense", "Counter", "Guard"};
        return defenses[(int)(Math.random()*defenses.length)];
    }

    private void updateStageBackground() {
        try {
            String path = null;
            if (currentStage >= 1 && currentStage <= stageBackgrounds.length) {
                path = stageBackgrounds[currentStage - 1];
            }
            if (path == null) path = "C:/Users/user/Documents/NetBeansProjects/Summon&Fight/sprites/Heaven.jpg";
            ImageIcon bgIcon = new ImageIcon(path);
            stageBgImage = bgIcon.getImage().getScaledInstance(900, 600, Image.SCALE_SMOOTH);
        } catch (Exception e) {
            stageBgImage = null;
            System.out.println("Unable to load background for stage " + currentStage + ": " + e.getMessage());
        }
        repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameWithSelect::new);
    }
}