
package com.mycompany.databaseproj;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import net.miginfocom.swing.MigLayout;

public class GamesPanel extends javax.swing.JPanel {

    private final boolean isAdmin;
    private final int playerId;

    // ================= DATABASE =================

    private final GameDAO gameDAO = new GameDAO();

    private final FavoriteGameDAO favoriteGameDAO =
            new FavoriteGameDAO();

    // ================= COLORS =================

    private final Color BACKGROUND = new Color(15, 19, 43);
    private final Color CARD_COLOR = new Color(35, 35, 65);
    private final Color CHIP_COLOR = new Color(38, 32, 65);

    private final Color PURPLE = new Color(78, 58, 115);
    private final Color LIGHT_PURPLE = new Color(190, 165, 225);

    private final Color MUTED = new Color(174, 170, 200);
    private final Color CYAN = new Color(170, 145, 215);
    private final Color PINK = new Color(220, 145, 190);

    // ================= COMPONENTS =================

    private JPanel gamesGrid;
    private JPanel categoriesPanel;

    private CustomTextField searchField;

    private String selectedCategory = "All Games";

    private final Map<String, GameSideButton> categoryButtons =
            new LinkedHashMap<>();

    private final Set<Integer> favorites = new HashSet<>();

    private final ArrayList<Game> games = new ArrayList<>();

    // ================= CONSTRUCTORS =================

    public GamesPanel(boolean isAdmin) {
        this(isAdmin, -1);
    }

    public GamesPanel(boolean isAdmin, int playerId) {

        initComponents();

        this.isAdmin = isAdmin;
        this.playerId = playerId;

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        loadGamesFromDatabase();

        if (!isAdmin && playerId > 0) {
            loadFavoritesFromDatabase();
        }

        init();
    }

    // ================= LOAD GAMES =================

    private void loadGamesFromDatabase() {

        games.clear();

        try {

            games.addAll(gameDAO.getAllGames());

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load games from database:\n"
                    + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= LOAD FAVORITES =================

    private void loadFavoritesFromDatabase() {

        favorites.clear();

        ArrayList<Integer> favoriteIds =
                favoriteGameDAO.getFavoriteGameIds(playerId);

        favorites.addAll(favoriteIds);
    }

    // ================= MAIN UI =================

    private void init() {

        JPanel content = new JPanel(new MigLayout(
                "insets 25, fillx, wrap 1, gapy 18",
                "[grow,fill]",
                "[]"
        ));

        content.setBackground(BACKGROUND);

        // ================= HEADER =================

        JPanel header = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]",
                "[]"
        ));

        header.setOpaque(false);

        JPanel titlePanel = new JPanel(new MigLayout(
                "insets 0, wrap 1, gapy 3",
                "[left]"
        ));

        titlePanel.setOpaque(false);

        JLabel title = new JLabel(
                isAdmin ? "Game Management" : "Explore Games"
        );

        title.setFont(new Font("Poppins", Font.BOLD, 30));
        title.setForeground(Color.WHITE);

        JLabel subTitle = new JLabel(
                isAdmin
                        ? "Manage your gaming collection"
                        : "Find your next adventure"
        );

        subTitle.setFont(new Font("Poppins", Font.PLAIN, 14));
        subTitle.setForeground(MUTED);

        titlePanel.add(title);
        titlePanel.add(subTitle);

        if (!isAdmin) {

            URL gamepadURL = getClass().getResource(
                    "/images/gamepad_purple.png"
            );

            if (gamepadURL != null) {

                Image gamepad = new ImageIcon(gamepadURL).getImage();

                JLabel padIcon = new JLabel() {

                    @Override
                    protected void paintComponent(Graphics g) {

                        super.paintComponent(g);

                        Graphics2D g2 = (Graphics2D) g.create();

                        g2.setRenderingHint(
                                RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BICUBIC
                        );

                        g2.drawImage(
                                gamepad,
                                0,
                                0,
                                getWidth(),
                                getHeight(),
                                this
                        );

                        g2.dispose();
                    }
                };

                padIcon.setPreferredSize(new Dimension(55, 55));
                padIcon.setOpaque(false);

                header.add(titlePanel, "growx");
                header.add(padIcon, "right, center");

            } else {

                header.add(titlePanel, "growx");
            }

        } else {

            JButton addGame = createHeaderButton("+ Add Game");

            addGame.addActionListener(e -> openAddGameFrame());

            header.add(titlePanel, "growx");
            header.add(addGame, "right, center");
        }

        content.add(header, "growx");

        // ================= TOTAL GAMES CARD =================

        JPanel cardsPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow,fill]",
                "[]"
        ));

        cardsPanel.setOpaque(false);

        JPanel totalGames = createCard(
                String.valueOf(games.size()),
                "Total Games",
                "/images/gamepad_white.png"
        );

        cardsPanel.add(totalGames, "left, w 260!, h 155!");

        content.add(cardsPanel, "growx, wrap");

        // ================= SEARCH =================

        JPanel searchPanel = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow]",
                "[]"
        ));

        searchPanel.setOpaque(false);

        searchField = new CustomTextField();

        searchField.setPlaceholder("Search Games...");
        searchField.setIcon("/images/searchIcon.png");
        searchField.setFocusColor(new Color(170, 140, 220));

        searchPanel.add(searchField, "growx, h 48!");

        content.add(searchPanel, "growx");

        // ================= CATEGORIES TITLE =================

        JLabel categoriesTitle = new JLabel("Browse Categories");

        categoriesTitle.setFont(
                new Font("Poppins", Font.BOLD, 17)
        );

        categoriesTitle.setForeground(Color.WHITE);

        content.add(categoriesTitle);

        // ================= CATEGORIES =================

        categoriesPanel = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 4, gap 8",
                "[grow,fill][grow,fill][grow,fill][grow,fill]"
        ));

        categoriesPanel.setOpaque(false);

        createCategoryButtons();

        content.add(categoriesPanel, "growx");

        // ================= GAMES HEADER =================

        JPanel gamesHeader = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]"
        ));

        gamesHeader.setOpaque(false);

        JLabel gamesTitle = new JLabel("Popular Games");

        gamesTitle.setFont(
                new Font("Poppins", Font.BOLD, 19)
        );

        gamesTitle.setForeground(Color.WHITE);

        JLabel viewAll = new JLabel("View All ->");

        viewAll.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        viewAll.setForeground(LIGHT_PURPLE);

        gamesHeader.add(gamesTitle);
        gamesHeader.add(viewAll, "right");

        content.add(gamesHeader, "growx");

        // ================= GAMES GRID =================

        gamesGrid = new JPanel(new MigLayout(
                "insets 0, fillx, gap 12",
                "[grow,fill][grow,fill][grow,fill][grow,fill]",
                "[]"
        ));

        gamesGrid.setOpaque(false);

        content.add(gamesGrid, "growx");

        refreshGames();

        updateCategoryButtons();

        // ================= SEARCH LISTENER =================

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {

            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshGames();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshGames();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshGames();
            }
        });

        // ================= SCROLL PANE =================

        JScrollPane cardsScroll = new JScrollPane(content);

        cardsScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        cardsScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        cardsScroll.setBorder(BorderFactory.createEmptyBorder());

        cardsScroll.setOpaque(false);
        cardsScroll.setBackground(BACKGROUND);

        cardsScroll.getViewport().setOpaque(false);
        cardsScroll.getViewport().setBackground(BACKGROUND);

        JScrollBar verticalBar = cardsScroll.getVerticalScrollBar();

        verticalBar.setPreferredSize(new Dimension(8, 0));
        verticalBar.setUnitIncrement(18);
        verticalBar.setOpaque(false);
        verticalBar.setBorder(BorderFactory.createEmptyBorder());

        verticalBar.setUI(
                new javax.swing.plaf.basic.BasicScrollBarUI() {

            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(155, 115, 205);
                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createEmptyButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createEmptyButton();
            }

            private JButton createEmptyButton() {

                JButton button = new JButton();

                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));

                return button;
            }

            @Override
            protected void paintTrack(
                    Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {
            }

            @Override
            protected void paintThumb(
                    Graphics g,
                    JComponent component,
                    java.awt.Rectangle bounds) {

                if (bounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(155, 115, 205));

                g2.fillRoundRect(
                        bounds.x + 2,
                        bounds.y + 2,
                        bounds.width - 4,
                        bounds.height - 4,
                        8,
                        8
                );

                g2.dispose();
            }
        });

        add(cardsScroll, BorderLayout.CENTER);
    }

    // ================= CREATE ALL CATEGORIES =================

    private void createCategoryButtons() {

        categoriesPanel.removeAll();
        categoryButtons.clear();

        addCategoryButton("All Games");

        if (!isAdmin) {
            addCategoryButton("Favorites");
        }

        for (GameGenre genre : GameGenre.values()) {

            String categoryName = genre.name();

            if (genre == GameGenre.Shooter) {
                categoryName = "Shooter / FPS";
            }

            addCategoryButton(categoryName);
        }

        categoriesPanel.revalidate();
        categoriesPanel.repaint();
    }

    // ================= ADD CATEGORY BUTTON =================

    private void addCategoryButton(String category) {

        GameSideButton button = new GameSideButton(
                category,
                ""
        );

        categoryButtons.put(category, button);

        button.addActionListener(e -> {

            selectedCategory = category;

            updateCategoryButtons();

            refreshGames();
        });

        categoriesPanel.add(button, "growx, h 38!");
    }

    // ================= CATEGORY TO GENRE =================

    private GameGenre getGenreFromCategory(String category) {

        if (category.equals("Shooter / FPS")) {
            return GameGenre.Shooter;
        }

        try {
            return GameGenre.valueOf(category);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    // ================= GENRE COMBO BOX =================
    // Used ONLY inside Add/Edit form, never inside game cards.

    private JComboBox<GameGenre> createGenreComboBox() {

        JComboBox<GameGenre> combo =
                new JComboBox<>(GameGenre.values());

        combo.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        combo.setForeground(Color.WHITE);
        combo.setBackground(CARD_COLOR);

        combo.setFocusable(false);
        combo.setOpaque(true);

        combo.setBorder(
                BorderFactory.createLineBorder(
                        new Color(100, 85, 135),
                        1
                )
        );

        combo.setPreferredSize(new Dimension(220, 35));

        combo.setRenderer(new DefaultListCellRenderer() {

            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                JLabel label = (JLabel) super
                        .getListCellRendererComponent(
                                list,
                                value,
                                index,
                                isSelected,
                                cellHasFocus
                        );

                label.setFont(
                        new Font("Poppins", Font.PLAIN, 12)
                );

                if (isSelected) {

                    label.setBackground(PURPLE);
                    label.setForeground(Color.WHITE);

                } else {

                    label.setBackground(CARD_COLOR);
                    label.setForeground(Color.WHITE);
                }

                label.setBorder(
                        BorderFactory.createEmptyBorder(5, 8, 5, 8)
                );

                return label;
            }
        });

        return combo;
    }

    // ================= CATEGORY BUTTONS STYLE =================

    private void updateCategoryButtons() {

        for (var entry : categoryButtons.entrySet()) {

            GameSideButton button = entry.getValue();

            button.setButtonColors(CHIP_COLOR, PURPLE);

            button.setBorderColors(
                    new Color(65, 57, 88),
                    LIGHT_PURPLE
            );

            if (entry.getKey().equals(selectedCategory)) {

                button.setSelected(true);
                button.setForeground(Color.WHITE);

            } else {

                button.setSelected(false);

                button.setForeground(
                        new Color(205, 195, 220)
                );
            }
        }
    }

    // ================= HEADER BUTTON =================

    private JButton createHeaderButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Poppins", Font.BOLD, 17)
        );

        button.setForeground(new Color(170, 140, 225));

        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);

        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setPreferredSize(new Dimension(140, 45));

        button.addMouseListener(
                new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setForeground(new Color(205, 180, 250));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setForeground(new Color(170, 140, 225));
            }
        });

        return button;
    }

    // ================= STAT CARD =================

    private JPanel createCard(
            String value,
            String description,
            String imagePath) {

        JPanel card = new JPanel(new MigLayout(
                "insets 16, fill, wrap 1",
                "[grow]",
                "[]push[]2[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(35, 42, 78));

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        22, 22
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        JLabel icon = new JLabel();

        URL imageURL = getClass().getResource(imagePath);

        if (imageURL != null) {

            ImageIcon original = new ImageIcon(imageURL);

            Image scaled = original.getImage().getScaledInstance(
                    25, 25,
                    Image.SCALE_SMOOTH
            );

            icon.setIcon(new ImageIcon(scaled));
        }

        JLabel valueLabel = new JLabel(value);

        valueLabel.setFont(
                new Font("Poppins", Font.BOLD, 30)
        );

        valueLabel.setForeground(Color.WHITE);

        JLabel descriptionLabel = new JLabel(description);

        descriptionLabel.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        descriptionLabel.setForeground(
                new Color(174, 183, 220)
        );

        card.add(icon, "left");
        card.add(valueLabel, "left");
        card.add(descriptionLabel, "left");

        return card;
    }

    // ================= REFRESH GAMES =================

    private void refreshGames() {

        if (gamesGrid == null) {
            return;
        }

        gamesGrid.removeAll();

        String search = searchField == null
                ? ""
                : searchField.getText().trim().toLowerCase();

        int count = 0;

        for (Game game : games) {

            String gameName = game.name == null
                    ? ""
                    : game.name.toLowerCase();

            String gameGenre = game.genre == null
                    ? ""
                    : game.genre.name().toLowerCase();

            boolean matchesSearch =
                    gameName.contains(search)
                    || gameGenre.contains(search);

            boolean matchesCategory;

            if (selectedCategory.equals("All Games")) {

                matchesCategory = true;

            } else if (selectedCategory.equals("Favorites")) {

                matchesCategory = favorites.contains(game.gameId);

            } else {

                GameGenre selectedGenre =
                        getGenreFromCategory(selectedCategory);

                matchesCategory =
                        selectedGenre != null
                        && game.genre == selectedGenre;
            }

            if (matchesSearch && matchesCategory) {

                JPanel card = createGameCard(game);

                count++;

                gamesGrid.add(
                        card,
                        "growx, h 350!"
                        + (count % 4 == 0 ? ", wrap" : "")
                );
            }
        }

        if (count == 0) {

            JLabel emptyLabel = new JLabel("No games found");

            emptyLabel.setFont(
                    new Font("Poppins", Font.PLAIN, 15)
            );

            emptyLabel.setForeground(MUTED);

            gamesGrid.add(
                    emptyLabel,
                    "span 4, center, gaptop 30"
            );
        }

        gamesGrid.revalidate();
        gamesGrid.repaint();
    }

    // ================= GAME CARD =================

    private JPanel createGameCard(Game game) {

        JPanel card = new JPanel(new MigLayout(
                "insets 0, fillx, wrap 1, gapy 0",
                "[grow,fill]",
                "[]"
        )) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(CARD_COLOR);

                g2.fillRoundRect(
                        0, 0,
                        getWidth(), getHeight(),
                        22, 22
                );

                g2.dispose();
            }
        };

        card.setOpaque(false);

        // ================= IMAGE =================

        JLabel imageLabel = new JLabel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setClip(
                        new RoundRectangle2D.Float(
                                0, 0,
                                getWidth(),
                                getHeight(),
                                22, 22
                        )
                );

                super.paintComponent(g2);

                g2.dispose();
            }
        };

        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);

        imageLabel.setPreferredSize(new Dimension(260, 145));

        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(45, 49, 83));

        ImageIcon original = getGameImage(game.imagePath);

        if (original != null) {

           ImageIcon gameImage = ImageLoader.loadImage(
        game.imagePath,
        260,
        145
);

if (gameImage != null) {
    imageLabel.setIcon(gameImage);
    imageLabel.setText("");}

        } else {

            imageLabel.setText(game.name);

            imageLabel.setForeground(Color.WHITE);

            imageLabel.setFont(
                    new Font("Poppins", Font.BOLD, 18)
            );
        }

        card.add(imageLabel, "growx, h 145!, wrap");

        // ================= INFO PANEL =================

        JPanel infoPanel = new JPanel(new MigLayout(
                "insets 10 14 10 14, fillx, wrap 1, gapy 5",
                "[grow]"
        ));

        infoPanel.setOpaque(false);

        // ================= GAME NAME =================
        // Plain JLabel: no text field, no white background, no border.

        JLabel nameLabel = new JLabel(
                game.name == null ? "" : game.name
        );

        nameLabel.setFont(
                new Font("Poppins", Font.BOLD, 16)
        );

        nameLabel.setForeground(Color.WHITE);

        // ================= DETAILS =================

        JPanel details = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]"
        ));

        details.setOpaque(false);

        // ================= AGE LABEL =================

        JLabel ageLabel = new JLabel(
                game.age == null ? "" : game.age
        );

        ageLabel.setFont(
                new Font("Poppins", Font.PLAIN, 14)
        );

        ageLabel.setForeground(Color.WHITE);

        // ================= RATING =================

        URL starURL = getClass().getResource("/images/star.png");

        JLabel starLabel = new JLabel();

        if (starURL != null) {

            ImageIcon starIcon = new ImageIcon(starURL);

            Image starImage = starIcon.getImage().getScaledInstance(
                    18, 18,
                    Image.SCALE_SMOOTH
            );

            starLabel.setIcon(new ImageIcon(starImage));
        }

        JLabel ratingLabel = new JLabel(
                game.rating == null ? "" : game.rating
        );

        ratingLabel.setFont(
                new Font("Poppins", Font.PLAIN, 14)
        );

        ratingLabel.setForeground(Color.WHITE);

        JPanel ratingPanel = new JPanel(new MigLayout(
                "insets 0, fill",
                "[][]",
                "[]"
        ));

        ratingPanel.setOpaque(false);

        ratingPanel.add(starLabel, "center");
        ratingPanel.add(ratingLabel, "center");

        details.add(ageLabel, "left");
        details.add(ratingPanel, "right");

        // ================= GENRE LABEL =================
        // Plain JLabel instead of the old white JComboBox.

        JLabel genreLabel = new JLabel(
                game.genre == null ? "" : game.genre.name()
        );

        genreLabel.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        genreLabel.setForeground(LIGHT_PURPLE);

        // ================= ACTIONS =================

        JPanel actions = new JPanel(new MigLayout(
                "insets 0, fillx",
                "[grow][]"
        ));

        actions.setOpaque(false);

        // ================= VIEW DETAILS =================

        JButton detailsButton = new JButton("-> View Details");

        detailsButton.setFont(
                new Font("Poppins", Font.PLAIN, 13)
        );

        detailsButton.setForeground(CYAN);

        detailsButton.setBorderPainted(false);
        detailsButton.setContentAreaFilled(false);
        detailsButton.setFocusPainted(false);

        detailsButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        detailsButton.addActionListener(
                e -> showGameDetails(game)
        );

        // ================= FAVORITE =================

        JButton favorite = new JButton();

        URL filledHeartURL = getClass().getResource(
                "/images/filledHeart.png"
        );

        URL heartURL = getClass().getResource(
                "/images/heart.png"
        );

        boolean isFavorite = favorites.contains(game.gameId);

        URL selectedHeartURL = isFavorite
                ? filledHeartURL
                : heartURL;

        if (selectedHeartURL != null) {

            ImageIcon heartIcon = new ImageIcon(selectedHeartURL);

            Image smallImage = heartIcon.getImage().getScaledInstance(
                    20, 20,
                    Image.SCALE_SMOOTH
            );

            favorite.setIcon(new ImageIcon(smallImage));
        }

        favorite.setBorderPainted(false);
        favorite.setContentAreaFilled(false);
        favorite.setFocusPainted(false);

        favorite.setCursor(new Cursor(Cursor.HAND_CURSOR));

        favorite.addActionListener(e -> {

            if (playerId <= 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Player information is not available.",
                        "Favorite Error",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            boolean success;

            if (favorites.contains(game.gameId)) {

                success = favoriteGameDAO.removeFavorite(
                        playerId,
                        game.gameId
                );

                if (success) {
                    favorites.remove(game.gameId);
                }

            } else {

                success = favoriteGameDAO.addFavorite(
                        playerId,
                        game.gameId
                );

                if (success) {
                    favorites.add(game.gameId);
                }
            }

            if (!success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Could not update favorite in database.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            refreshGames();
        });

        // ================= EDIT BUTTON =================

        JButton editButton = new JButton("Edit");

        editButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        editButton.setForeground(LIGHT_PURPLE);

        editButton.setBorderPainted(false);
        editButton.setContentAreaFilled(false);
        editButton.setFocusPainted(false);

        editButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        editButton.addActionListener(
                e -> openEditGameFrame(game)
        );

        // ================= DELETE BUTTON =================

        JButton deleteButton = new JButton("Delete");

        URL deleteURL = getClass().getResource("/images/delete.png");

        if (deleteURL != null) {

            ImageIcon deleteIcon = new ImageIcon(deleteURL);

            Image deleteImage = deleteIcon.getImage().getScaledInstance(
                    20, 20,
                    Image.SCALE_SMOOTH
            );

            deleteButton.setIcon(new ImageIcon(deleteImage));
        }

        deleteButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        deleteButton.setForeground(PINK);

        deleteButton.setBorderPainted(false);
        deleteButton.setContentAreaFilled(false);
        deleteButton.setFocusPainted(false);

        deleteButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        deleteButton.addActionListener(
                e -> deleteGame(game)
        );

        // ================= ADMIN / PLAYER =================

        if (!isAdmin) {

            actions.add(detailsButton);
            actions.add(favorite, "right");

        } else {

            actions.add(deleteButton);
            actions.add(editButton, "right");
        }

        // ================= ADD COMPONENTS =================

        infoPanel.add(nameLabel, "growx");
        infoPanel.add(details, "growx");
        infoPanel.add(genreLabel, "growx");
        infoPanel.add(actions, "growx");

        card.add(infoPanel, "growx");

        return card;
    }

    // ================= GET GAME IMAGE =================

    private ImageIcon getGameImage(String imagePath) {

        if (imagePath == null || imagePath.trim().isEmpty()) {
            return null;
        }

        URL imageURL = getClass().getResource(imagePath);

        if (imageURL != null) {
            return new ImageIcon(imageURL);
        }

        File file = new File(imagePath);

        if (file.exists()) {
            return new ImageIcon(imagePath);
        }

        return null;
    }

    // ================= SHOW GAME DETAILS =================

    private void showGameDetails(Game game) {

        java.awt.Window window =
                javax.swing.SwingUtilities.getWindowAncestor(this);

        if (window instanceof mainFrame) {

            ((mainFrame) window).showGameInfo(game);
        }
    }

    // ================= DELETE GAME =================

    private void deleteGame(Game game) {

        int result = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete " + game.name + "?",
                "Delete Game",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean deleted = gameDAO.deleteGame(game.gameId);

            if (!deleted) {

                JOptionPane.showMessageDialog(
                        this,
                        "Game was not deleted.",
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return;
            }

            games.remove(game);
            favorites.remove(game.gameId);

            refreshGames();

            JOptionPane.showMessageDialog(
                    this,
                    "Game deleted successfully!",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not delete game:\n" + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ================= ADD GAME =================

    private void openAddGameFrame() {

        openGameForm(null);
    }

    // ================= EDIT GAME =================

    private void openEditGameFrame(Game game) {

        openGameForm(game);
    }

    // ================= ADD / EDIT GAME FORM =================

    private void openGameForm(Game gameToEdit) {

        boolean isEditing = gameToEdit != null;

        JFrame gameFrame = new JFrame(
                isEditing ? "Edit Game" : "Add New Game"
        );

        gameFrame.setSize(500, 750);

        gameFrame.setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        gameFrame.setResizable(false);
        gameFrame.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new MigLayout(
                "fillx, wrap 1, insets 25 30 25 30, gapy 6",
                "[grow, fill]"
        ));

        panel.setBackground(BACKGROUND);

        // ================= TITLE =================

        JLabel title = new JLabel(
                isEditing ? "Edit Game" : "Add New Game"
        );

        title.setFont(
                new Font("Poppins", Font.BOLD, 23)
        );

        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel(
                isEditing
                        ? "Update your game information"
                        : "Add a new game to your GameCafe collection"
        );

        subtitle.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        subtitle.setForeground(MUTED);

        panel.add(title);
        panel.add(subtitle, "gapbottom 12");

        // ================= GAME NAME =================

        JLabel nameLabel = createFormLabel("Game Name");

        CustomTextField2 nameField = new CustomTextField2();

        nameField.setPlaceholder("Enter game name");
        nameField.setBackgroundColor(CARD_COLOR);
        nameField.setBorderColor(new Color(100, 85, 135));
        nameField.setFocusColor(LIGHT_PURPLE);
        nameField.setIcon("/images/gamepad_white.png");

        if (isEditing) {
            nameField.setText(gameToEdit.name);
        }

        panel.add(nameLabel);
        panel.add(nameField, "h 38!, gapbottom 5");

        // ================= CATEGORY =================

        JLabel categoryLabel = createFormLabel("Category");

        JComboBox<GameGenre> categoryCombo = createGenreComboBox();

        categoryCombo.setPreferredSize(new Dimension(220, 38));

        if (isEditing) {
            categoryCombo.setSelectedItem(gameToEdit.genre);
        }

        panel.add(categoryLabel);
        panel.add(categoryCombo, "h 38!, gapbottom 5");

        // ================= AGE =================

        JLabel ageLabel = createFormLabel("Age Rating");

        CustomTextField2 ageField = new CustomTextField2();

        ageField.setPlaceholder("Example: 12+");
        ageField.setBackgroundColor(CARD_COLOR);
        ageField.setBorderColor(new Color(100, 85, 135));
        ageField.setFocusColor(LIGHT_PURPLE);

        if (isEditing) {
            ageField.setText(gameToEdit.age);
        }

        panel.add(ageLabel);
        panel.add(ageField, "h 38!, gapbottom 5");

        // ================= RATING =================

        JLabel ratingLabel = createFormLabel("Rating");

        CustomTextField2 ratingField = new CustomTextField2();

        ratingField.setPlaceholder("Example: 4.5");
        ratingField.setBackgroundColor(CARD_COLOR);
        ratingField.setBorderColor(new Color(100, 85, 135));
        ratingField.setFocusColor(LIGHT_PURPLE);

        if (isEditing) {
            ratingField.setText(gameToEdit.rating);
        }

        panel.add(ratingLabel);
        panel.add(ratingField, "h 38!, gapbottom 5");

        // ================= GAME IMAGE =================

        JLabel imageLabel = createFormLabel("Game Image");

        CustomTextField2 imagePathField = new CustomTextField2();

        imagePathField.setPlaceholder("Choose game image");
        imagePathField.setEditable(false);
        imagePathField.setFocusable(false);
        imagePathField.setBackgroundColor(CARD_COLOR);
        imagePathField.setBorderColor(new Color(100, 85, 135));

        if (isEditing && gameToEdit.imagePath != null) {
            imagePathField.setText(gameToEdit.imagePath);
        }

        GameSideButton browseButton = new GameSideButton(
                "Browse",
                ""
        );

        browseButton.setIcon(null);

        browseButton.setFont(
                new Font("Poppins", Font.BOLD, 11)
        );

        browseButton.setForeground(LIGHT_PURPLE);

        browseButton.setButtonColors(
                CARD_COLOR,
                PURPLE
        );

        browseButton.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        browseButton.setPreferredSize(new Dimension(100, 38));

        browseButton.addActionListener(e -> {

            browseButton.setSelected(false);

            javax.swing.JFileChooser chooser =
                    new javax.swing.JFileChooser();

            chooser.setFileFilter(
                    new javax.swing.filechooser.FileNameExtensionFilter(
                            "Image Files",
                            "jpg",
                            "jpeg",
                            "png"
                    )
            );

            int result = chooser.showOpenDialog(gameFrame);

            if (result == javax.swing.JFileChooser.APPROVE_OPTION) {

                imagePathField.setText(
                        chooser.getSelectedFile().getAbsolutePath()
                );
            }
        });

        panel.add(imageLabel);

        JPanel imagePanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 8",
                "[grow][100!]"
        ));

        imagePanel.setOpaque(false);

        imagePanel.add(imagePathField, "growx, h 38!");
        imagePanel.add(browseButton, "h 38!");

        panel.add(imagePanel, "growx, gapbottom 5");

        // ================= DESCRIPTION =================

        JLabel descriptionLabel = createFormLabel("Description");

        JTextArea descriptionArea = new JTextArea();

        descriptionArea.setFont(
                new Font("Poppins", Font.PLAIN, 12)
        );

        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setBackground(CARD_COLOR);
        descriptionArea.setCaretColor(Color.WHITE);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        descriptionArea.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(100, 85, 135),
                                1
                        ),
                        BorderFactory.createEmptyBorder(
                                8, 10, 8, 10
                        )
                )
        );

        if (isEditing && gameToEdit.description != null) {
            descriptionArea.setText(gameToEdit.description);
        }

        JScrollPane descriptionScroll = new JScrollPane(
                descriptionArea
        );

        descriptionScroll.setBorder(null);

        descriptionScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        descriptionScroll.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        panel.add(descriptionLabel);

        panel.add(
                descriptionScroll,
                "growx, h 100!, gapbottom 12"
        );

        // ================= BUTTONS =================

        JPanel buttonsPanel = new JPanel(new MigLayout(
                "insets 0, fillx, gap 10",
                "[grow][grow]"
        ));

        buttonsPanel.setOpaque(false);

        GameSideButton saveButton = new GameSideButton(
                isEditing ? "Update Game" : "Save Game",
                ""
        );

        saveButton.setIcon(null);

        saveButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        saveButton.setForeground(Color.WHITE);

        saveButton.setButtonColors(
                PURPLE,
                new Color(110, 80, 155)
        );

        saveButton.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        GameSideButton cancelButton = new GameSideButton(
                "Cancel",
                ""
        );

        cancelButton.setIcon(null);

        cancelButton.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        cancelButton.setForeground(LIGHT_PURPLE);

        cancelButton.setButtonColors(
                CARD_COLOR,
                PURPLE
        );

        cancelButton.setBorderColors(
                new Color(100, 85, 135),
                LIGHT_PURPLE
        );

        buttonsPanel.add(saveButton, "growx, h 42!");
        buttonsPanel.add(cancelButton, "growx, h 42!");

        panel.add(buttonsPanel, "growx");

        // ================= SAVE / UPDATE =================

        saveButton.addActionListener(e -> {

            saveButton.setSelected(false);

            String name = nameField.getText().trim();

            GameGenre genre =
                    (GameGenre) categoryCombo.getSelectedItem();

            String age = ageField.getText().trim();

            String rating = ratingField.getText().trim();

            String imagePath = imagePathField.getText().trim();

            String description =
                    descriptionArea.getText().trim();

            // ================= VALIDATION =================

            if (name.isEmpty()
                    || genre == null
                    || age.isEmpty()
                    || rating.isEmpty()) {

                JOptionPane.showMessageDialog(
                        gameFrame,
                        "Please fill all required fields!",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // ================= RATING VALIDATION =================

            try {

                double ratingValue = Double.parseDouble(rating);

                if (ratingValue < 0 || ratingValue > 10) {

                    JOptionPane.showMessageDialog(
                            gameFrame,
                            "Rating must be between 0 and 10!",
                            "Invalid Rating",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        gameFrame,
                        "Please enter a valid rating!",
                        "Invalid Rating",
                        JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            // ================= EDIT EXISTING GAME =================

            if (isEditing) {

                Game updatedGame = new Game(
                        gameToEdit.gameId,
                        name,
                        genre,
                        age,
                        rating,
                        imagePath,
                        description
                );

                try {

                    boolean updated =
                            gameDAO.updateGame(updatedGame);

                    if (!updated) {

                        JOptionPane.showMessageDialog(
                                gameFrame,
                                "Game was not updated.",
                                "Update Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    gameToEdit.name = name;
                    gameToEdit.genre = genre;
                    gameToEdit.age = age;
                    gameToEdit.rating = rating;
                    gameToEdit.imagePath = imagePath;
                    gameToEdit.description = description;

                    refreshGames();

                    JOptionPane.showMessageDialog(
                            gameFrame,
                            "Game updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    gameFrame.dispose();

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(
                            gameFrame,
                            "Could not update game:\n"
                            + ex.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }

            } else {

                // ================= ADD NEW GAME =================

                Game newGame = new Game(
                        0,
                        name,
                        genre,
                        age,
                        rating,
                        imagePath,
                        description
                );

                try {

                    int newId = gameDAO.addGame(newGame);

                    if (newId <= 0) {

                        JOptionPane.showMessageDialog(
                                gameFrame,
                                "Game could not be added.",
                                "Database Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    newGame.gameId = newId;

                    games.add(newGame);

                    refreshGames();

                    JOptionPane.showMessageDialog(
                            gameFrame,
                            "Game added successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    gameFrame.dispose();

                } catch (SQLException ex) {

                    JOptionPane.showMessageDialog(
                            gameFrame,
                            "Could not add game:\n"
                            + ex.getMessage(),
                            "Database Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        // ================= CANCEL =================

        cancelButton.addActionListener(e -> {

            cancelButton.setSelected(false);

            gameFrame.dispose();
        });

        gameFrame.setContentPane(panel);

        gameFrame.setVisible(true);
    }

    // ================= FORM LABEL =================

    private JLabel createFormLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(
                new Font("Poppins", Font.BOLD, 12)
        );

        label.setForeground(LIGHT_PURPLE);

        return label;
    }
    // ================= GENERATED CODE =================



    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents

}
    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
