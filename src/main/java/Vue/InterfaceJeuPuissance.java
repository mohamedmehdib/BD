package Vue;

import db.GameService;
import Model.AgentAI;
import Model.Game;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import Model.Joueur;
import Model.Partie;

public class InterfaceJeuPuissance {

    class CoupRecord {
        private String ligne;
        private String colonne;

        public CoupRecord(int ligne, int colonne) {
            this.ligne = String.valueOf(ligne);
            this.colonne = String.valueOf(colonne);
        }

        public String getLigne() { return ligne; }
        public String getColonne() { return colonne; }
    }

    private static final int LIGNES = 6;
    private static final int COLONNES = 7;
    private static final int TAILLE_CASE = 50;
    private static final int TAILLE_TEXTE = 14;
    private static final int VIDE = 0;
    private static final int JOUEUR_1 = 1;
    private static final int JOUEUR_2 = 2;
    private static final int[][] DIRS = { { 1, 0 }, { 0, 1 }, { 1, 1 }, { 1, -1 } };

    private Button[][] tabButton;
    private int[][] grilleEtat;
    private int joueurCourant = JOUEUR_1;
    private boolean partieFinie = false;

    private final String nomJoueur1 = "Joueur 1";
    private String nomJoueur2 = "Joueur 2";
    private int scoreJoueur1 = 0;
    private int scoreJoueur2 = 0;

    private int idJ1 = -1;
    private int idJ2 = -1;
    private int idPartie = -1;
    private int coupsCount = 0;

    private GameService gameService;
    private boolean modeIA = false;
    private AgentAI agentIA;
    private Game gameModel;

    private Label labelScoreJ1;
    private Label labelScoreJ2;
    private BorderPane root;
    private VBox menuContainer;
    private VBox mainContainer;

    private Stage stage;

    private ObservableList<CoupRecord> coupsJ1 = FXCollections.observableArrayList();
    private ObservableList<CoupRecord> coupsJ2 = FXCollections.observableArrayList();
    private TableView<CoupRecord> tableCoupsJ1;
    private TableView<CoupRecord> tableCoupsJ2;

    public InterfaceJeuPuissance() {
        this.gameService = new GameService();
        grilleEtat = new int[LIGNES][COLONNES];
    }

private void demarrerNouvellePartie() {
        try {
            idJ1 = gameService.getOrCreateJoueurs(nomJoueur1, 400);
            idJ2 = gameService.getOrCreateJoueurs(nomJoueur2, 400);
            scoreJoueur1 = gameService.getJoueur(idJ1).getScore();
            scoreJoueur2 = gameService.getJoueur(idJ2).getScore();
            idPartie = gameService.creerPartie(idJ1, idJ2, 1);
            coupsCount = 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setMenu(VBox menu) {
        this.menuContainer = menu;
    }

    public void setMainContainer(VBox vbox) {
        this.mainContainer = vbox;
    }

    public void setRoot(BorderPane root) {
        this.root = root;
    }

    public BorderPane getRoot() {
        return root;
    }

    public void afficherMenu(VBox vbox) {
        this.menuContainer = vbox;
        
        try {
            idJ1 = gameService.getOrCreateJoueurs(nomJoueur1, 400);
            idJ2 = gameService.getOrCreateJoueurs(nomJoueur2, 400);
            scoreJoueur1 = gameService.getJoueur(idJ1).getScore();
            scoreJoueur2 = gameService.getJoueur(idJ2).getScore();
            idPartie = gameService.creerPartie(idJ1, idJ2, 1);
            coupsCount = 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        BorderPane grille = creerGrille();
        VBox content = new VBox(vbox, grille);
        content.setSpacing(0);

        if (stage == null || !stage.isShowing()) {
            stage = new Stage();
            stage.setTitle("Puissance 4");
        }
        stage.setScene(new Scene(content, 1000, 500));
        stage.setX(100);
        stage.setY(100);
        stage.show();
        stage.toFront();
    }

    public Stage getStage() {
        return stage;
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public BorderPane creerGrille() {
        BorderPane newRoot = new BorderPane();
        
        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setAlignment(Pos.CENTER);
        grid.setPadding(new Insets(20));

        tabButton = new Button[LIGNES][COLONNES];
        grilleEtat = new int[LIGNES][COLONNES];

        for (int i = 0; i < LIGNES; i++) {
            for (int j = 0; j < COLONNES; j++) {
                Button btn = new Button(i + "" + j);
                btn.setPrefSize(TAILLE_CASE, TAILLE_CASE);
                btn.setMinSize(TAILLE_CASE, TAILLE_CASE);
                btn.setMaxSize(TAILLE_CASE, TAILLE_CASE);
                btn.setStyle(styleCase(VIDE));
                final int colonne = j;
                btn.setOnAction(e -> jouerColonne(colonne));
                tabButton[i][j] = btn;
                grid.add(btn, j, i);
            }
        }

        VBox panneauJ1 = new VBox(12);
        panneauJ1.setPadding(new Insets(20));
        panneauJ1.setAlignment(Pos.CENTER_LEFT);
        panneauJ1.setMinWidth(150);

        VBox panneauJ2 = new VBox(12);
        panneauJ2.setPadding(new Insets(20));
        panneauJ2.setAlignment(Pos.CENTER_RIGHT);
        panneauJ2.setMinWidth(150);

        labelScoreJ1 = new Label("Score : " + scoreJoueur1);
        labelScoreJ2 = new Label("Score : " + scoreJoueur2);
        Label nom1 = new Label("Nom : " + nomJoueur1 + " (rouge)");
        Label nom2 = new Label("Nom : " + nomJoueur2 + " (jaune)");

        tableCoupsJ1 = new TableView<>();
        tableCoupsJ1.setPrefHeight(300);
        tableCoupsJ1.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableCoupsJ1.getColumns().clear();
        TableColumn<CoupRecord, String> colL1 = new TableColumn<>("L");
        colL1.setCellFactory(col -> new javafx.scene.control.TableCell<CoupRecord, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                setText(empty ? null : item);
            }
        });
        colL1.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLigne()));
        TableColumn<CoupRecord, String> colC1 = new TableColumn<>("C");
        colC1.setCellFactory(col -> new javafx.scene.control.TableCell<CoupRecord, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                setText(empty ? null : item);
            }
        });
        colC1.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getColonne()));
        colL1.setPrefWidth(40);
        colC1.setPrefWidth(40);
        tableCoupsJ1.getColumns().addAll(colL1, colC1);
        tableCoupsJ1.setItems(coupsJ1);

        tableCoupsJ2 = new TableView<>();
        tableCoupsJ2.setPrefHeight(300);
        tableCoupsJ2.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableCoupsJ2.getColumns().clear();
        TableColumn<CoupRecord, String> colL2 = new TableColumn<>("L");
        colL2.setCellFactory(col -> new javafx.scene.control.TableCell<CoupRecord, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                setText(empty ? null : item);
            }
        });
        colL2.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLigne()));
        TableColumn<CoupRecord, String> colC2 = new TableColumn<>("C");
        colC2.setCellFactory(col -> new javafx.scene.control.TableCell<CoupRecord, String>() {
            @Override protected void updateItem(String item, boolean empty) {
                setText(empty ? null : item);
            }
        });
        colC2.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getColonne()));
        colL2.setPrefWidth(40);
        colC2.setPrefWidth(40);
        tableCoupsJ2.getColumns().addAll(colL2, colC2);
        tableCoupsJ2.setItems(coupsJ2);

        panneauJ1.getChildren().addAll(nom1, labelScoreJ1, new Label("Coups:"), tableCoupsJ1);
        panneauJ2.getChildren().addAll(nom2, labelScoreJ2, new Label("Coups:"), tableCoupsJ2);

        newRoot.setLeft(panneauJ1);
        newRoot.setCenter(grid);
        newRoot.setRight(panneauJ2);
        BorderPane.setAlignment(panneauJ1, Pos.CENTER_LEFT);
        BorderPane.setAlignment(panneauJ2, Pos.CENTER_RIGHT);

        return newRoot;
    }

public void dessiner() {
        modeIA = false;
        nomJoueur2 = "Joueur 2";
        joueurCourant = JOUEUR_1;
        partieFinie = false;
        scoreJoueur1 = 0;
        scoreJoueur2 = 0;
        gameModel = new Game();
        coupsJ1.clear();
        coupsJ2.clear();

        try {
            idJ1 = gameService.getOrCreateJoueurs(nomJoueur1, 400);
            idJ2 = gameService.getOrCreateJoueurs(nomJoueur2, 400);
            scoreJoueur1 = gameService.getJoueur(idJ1).getScore();
            scoreJoueur2 = gameService.getJoueur(idJ2).getScore();
            idPartie = gameService.creerPartie(idJ1, idJ2, 1);
            coupsCount = 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        BorderPane grille = creerGrille();
        VBox vbox = new VBox(menuContainer, grille);
        vbox.setSpacing(0);

        if (stage == null || !stage.isShowing()) {
            stage = new Stage();
            stage.setTitle("Puissance 4");
        }
        stage.setScene(new Scene(vbox, 1000, 500));
        stage.show();
    }
    
    private void reinitialiserGrille() {
        grilleEtat = new int[LIGNES][COLONNES];
        for (int i = 0; i < LIGNES; i++) {
            for (int j = 0; j < COLONNES; j++) {
                if (tabButton != null && tabButton[i] != null && tabButton[i][j] != null) {
                    tabButton[i][j].setStyle(styleCase(VIDE));
                }
            }
        }
    }

public void dessinerContreIA() {
        modeIA = true;
        nomJoueur2 = "Ordi";
        agentIA = new AgentAI(999, "Ordi");
        joueurCourant = JOUEUR_1;
        partieFinie = false;
        scoreJoueur1 = 0;
        scoreJoueur2 = 0;
        gameModel = new Game();
        coupsJ1.clear();
        coupsJ2.clear();

        try {
            idJ1 = gameService.getOrCreateJoueurs(nomJoueur1, 400);
            idJ2 = gameService.getOrCreateJoueurs(nomJoueur2, 400);
            idPartie = gameService.creerPartie(idJ1, idJ2, 2);
            coupsCount = 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
        }

        BorderPane grille = creerGrille();
        VBox vbox = new VBox(menuContainer, grille);
        vbox.setSpacing(0);

        if (stage == null || !stage.isShowing()) {
            stage = new Stage();
            stage.setTitle("Puissance 4 - Contre l'ordinateur");
        }
        stage.setScene(new Scene(vbox, 1000, 500));
        stage.show();

        if (labelScoreJ1 != null) labelScoreJ1.setText("Score : 0");
        if (labelScoreJ2 != null) labelScoreJ2.setText("Score : 0");
    }

    private void jouerColonne(int col) {
        if (partieFinie) {
            return;
        }
        int ligne = trouverLigneLibre(col);
        if (ligne == -1) {
            return;
        }

        grilleEtat[ligne][col] = joueurCourant;
        tabButton[ligne][col].setStyle(styleCase(joueurCourant));

        if (joueurCourant == JOUEUR_1) {
            coupsJ1.add(new CoupRecord(ligne, col));
        } else {
            coupsJ2.add(new CoupRecord(ligne, col));
        }

        coupsCount++;
        int coupJ1 = (joueurCourant == JOUEUR_1) ? col : -1;
        int coupJ2 = (joueurCourant == JOUEUR_2) ? col : -1;

        try {
            gameService.sauvegarderCoup(idPartie, coupJ1, coupJ2);
            if (gameModel != null) {
                gameModel.setCoup(ligne, col, joueurCourant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        if (estGagnant(ligne, col, joueurCourant)) {
            partieFinie = true;
            if (joueurCourant == JOUEUR_1) {
                scoreJoueur1++;
                try {
                    System.out.println("Calling mettreAJourScore for winner idJ1=" + idJ1 + " +10");
                    gameService.mettreAJourScore(idJ1, 10);
                    System.out.println("Calling mettreAJourScore for loser idJ2=" + idJ2 + " -5");
                    gameService.mettreAJourScore(idJ2, -5);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            } else {
                scoreJoueur2++;
                try {
                    System.out.println("Calling mettreAJourScore for winner idJ2=" + idJ2 + " +10");
                    gameService.mettreAJourScore(idJ2, 10);
                    System.out.println("Calling mettreAJourScore for loser idJ1=" + idJ1 + " -5");
                    gameService.mettreAJourScore(idJ1, -5);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
            try {
                Joueur j1 = gameService.getJoueur(idJ1);
                Joueur j2 = gameService.getJoueur(idJ2);
                labelScoreJ1.setText("Score : " + j1.getScore());
                labelScoreJ2.setText("Score : " + j2.getScore());
            } catch (SQLException e) {
                labelScoreJ1.setText("Score : " + scoreJoueur1);
                labelScoreJ2.setText("Score : " + scoreJoueur2);
            }
            return;
        }

        if (grillePleine()) {
            partieFinie = true;
            return;
        }

        if (modeIA && joueurCourant == JOUEUR_1) {
            joueurCourant = JOUEUR_2;
            jouerTourIA();
            return;
        }

        joueurCourant = (joueurCourant == JOUEUR_1) ? JOUEUR_2 : JOUEUR_1;
    }

    private void jouerTourIA() {
        if (partieFinie) return;

        try {
            Thread.sleep(300);
        } catch (InterruptedException e) {}

        int col = agentIA.choisirCoup(gameModel);
        int ligne = trouverLigneLibre(col);
        if (ligne == -1) {
            jouerTourIA();
            return;
        }

        grilleEtat[ligne][col] = JOUEUR_2;
        tabButton[ligne][col].setStyle(styleCase(JOUEUR_2));

        coupsCount++;
        try {
            gameService.sauvegarderCoup(idPartie, -1, col);
            gameModel.setCoup(ligne, col, 2);
        } catch (SQLException e) {
            e.printStackTrace();
        }

if (estGagnant(ligne, col, JOUEUR_2)) {
            partieFinie = true;
            scoreJoueur2++;
            try {
                System.out.println("Calling mettreAJourScore for winner idJ2=" + idJ2 + " +10");
                gameService.mettreAJourScore(idJ2, 10);
                System.out.println("Calling mettreAJourScore for loser idJ1=" + idJ1 + " -5");
                gameService.mettreAJourScore(idJ1, -5);
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                Joueur j1 = gameService.getJoueur(idJ1);
                Joueur j2 = gameService.getJoueur(idJ2);
                labelScoreJ1.setText("Score : " + j1.getScore());
                labelScoreJ2.setText("Score : " + j2.getScore());
            } catch (SQLException e) {
                labelScoreJ1.setText("Score : " + scoreJoueur1);
                labelScoreJ2.setText("Score : " + scoreJoueur2);
            }
            return;
        }

        if (grillePleine()) {
            partieFinie = true;
            return;
        }

        joueurCourant = JOUEUR_1;
    }

    private int trouverLigneLibre(int col) {
        for (int ligne = LIGNES - 1; ligne >= 0; ligne--) {
            if (grilleEtat[ligne][col] == VIDE) {
                return ligne;
            }
        }
        return -1;
    }

    private boolean grillePleine() {
        for (int col = 0; col < COLONNES; col++) {
            if (grilleEtat[0][col] == VIDE) {
                return false;
            }
        }
        return true;
    }

    private boolean estGagnant(int lig, int col, int joueur) {
        for (int[] d : DIRS) {
            int n = 1 + compterSens(lig, col, d[0], d[1], joueur) + compterSens(lig, col, -d[0], -d[1], joueur);
            if (n >= 4) {
                return true;
            }
        }
        return false;
    }

    private int compterSens(int lig, int col, int dLig, int dCol, int joueur) {
        int n = 0;
        for (int i = lig + dLig, j = col + dCol; i >= 0 && i < LIGNES && j >= 0 && j < COLONNES
                && grilleEtat[i][j] == joueur; i += dLig, j += dCol) {
            n++;
        }
        return n;
    }

    private String styleCase(int etat) {
        String c = etat == JOUEUR_1 ? "#ff4d4d" : etat == JOUEUR_2 ? "#ffd11a" : "#d9d9d9";
        return "-fx-font-size: " + TAILLE_TEXTE + "px;-fx-background-color: " + c + ";-fx-border-color: #404040;"
                + "-fx-border-width: 0.5px;-fx-text-fill: black;-fx-padding: 0;-fx-font-family: 'Arial';";
    }

    public Partie getPartieEnCours() {
        if (idPartie == -1) return null;
        try {
            return gameService.getPartie(idPartie);
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public int[][] getGrilleEtat() {
        return grilleEtat;
    }

    public String getNomJoueur1() {
        return nomJoueur1;
    }

    public String getNomJoueur2() {
        return nomJoueur2;
    }

    public int getJoueurCourant() {
        return joueurCourant;
    }

    public boolean isPartieFinie() {
        return partieFinie;
    }

    public void jouerCoupsImportes(String[] coups) {
        if (coups == null) return;
        for (String c : coups) {
            if (c == null || c.trim().isEmpty() || partieFinie) continue;
            try {
                int col = Integer.parseInt(c.trim());
                if (col < 0 || col >= COLONNES) continue;
                int ligne = trouverLigneLibre(col);
                if (ligne == -1) continue;

                grilleEtat[ligne][col] = joueurCourant;
                tabButton[ligne][col].setStyle(styleCase(joueurCourant));

                if (joueurCourant == JOUEUR_1) {
                    coupsJ1.add(new CoupRecord(ligne, col));
                } else {
                    coupsJ2.add(new CoupRecord(ligne, col));
                }

                coupsCount++;
                if (gameModel != null) {
                    gameModel.setCoup(ligne, col, joueurCourant);
                }

                if (estGagnant(ligne, col, joueurCourant)) {
                    partieFinie = true;
                    return;
                }
                if (grillePleine()) {
                    partieFinie = true;
                    return;
                }
                joueurCourant = (joueurCourant == JOUEUR_1) ? JOUEUR_2 : JOUEUR_1;
            } catch (NumberFormatException e) {
                // skip invalid entries
            }
        }
    }

}