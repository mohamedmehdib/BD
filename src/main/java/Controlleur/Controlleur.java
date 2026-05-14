package Controlleur;

import Vue.InterfaceJeuPuissance;
import db.GameService;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.control.MenuBar;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import Model.Coup;
import Model.GestionModel;
import Model.Joueur;
import Model.Partie;

public class Controlleur {
    private GameService gameService = new GameService();
    private InterfaceJeuPuissance interfaceJeu;
    private BorderPane root;
    private MenuBar menuBar;
    private Stage stage;

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    public Controlleur() {
        interfaceJeu = new InterfaceJeuPuissance();
        root = interfaceJeu.getRoot();
        crearMenu();
    }

    private void crearMenu() {
        menuBar = new MenuBar();

        Menu partieMenu = new Menu("Partie");
        MenuItem lancerPartie = new MenuItem("Lancer une partie");
        MenuItem enregistrerPartie = new MenuItem("Enregistrer la partie");
        MenuItem partieOrdi = new MenuItem("Partie contre l'ordinateur");
        MenuItem importerSub = new MenuItem("Importer une partie");
        Menu exporterSub = new Menu("Exporter une partie");

        lancerPartie.setOnAction(e -> interfaceJeu.dessiner());
        enregistrerPartie.setOnAction(e -> enregistrerPartie());
        partieOrdi.setOnAction(e -> partieContreOrdi());
        importerSub.setOnAction(e -> importerPartie());
        
        partieMenu.getItems().addAll(lancerPartie, enregistrerPartie, partieOrdi, importerSub, exporterSub);

        Menu classementMenu = new Menu("Classement");
        MenuItem listeJoueurs = new MenuItem("La liste des joueurs");
        MenuItem listeJoueursParties = new MenuItem("La liste des joueurs selon nombre de parties jouées");

        listeJoueurs.setOnAction(e -> afficherListeJoueurs());
        listeJoueursParties.setOnAction(e -> afficherListeJoueursParties());

        classementMenu.getItems().addAll(listeJoueurs, listeJoueursParties);

        Menu joueurMenu = new Menu("Joueur");
        MenuItem detailsJoueur = new MenuItem("Détails joueur");
        MenuItem historiqueJoueur = new MenuItem("Historique du joueur");

        detailsJoueur.setOnAction(e -> detailsJoueur());
        historiqueJoueur.setOnAction(e -> historiqueJoueur());

        joueurMenu.getItems().addAll(detailsJoueur, historiqueJoueur);

        Menu quitterMenu = new Menu("Quitter");
        MenuItem quitter = new MenuItem("Quitter");
        quitter.setOnAction(e -> {
            if (stage != null) {
                stage.close();
            } else {
                Platform.exit();
            }
        });
        quitterMenu.getItems().add(quitter);

        menuBar.getMenus().addAll(partieMenu, classementMenu, joueurMenu, quitterMenu);
    }

    private void enregistrerPartie() {
        Partie partie = interfaceJeu.getPartieEnCours();
        if (partie == null) {
            afficherFenetreSimple("Aucune partie", "Aucune partie en cours à enregistrer.");
            return;
        }

        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm");
        String dateStr = sdf.format(partie.getDatePartie());
        String fileName = dateStr + " " + partie.getIdJ1() + " " + partie.getIdJ2() + ".txt";

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer la partie");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers texte", "*.txt"));
        fileChooser.setInitialFileName(fileName);

        File file = fileChooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }

        try {
            Joueur j1 = gameService.getJoueur(partie.getIdJ1());
            Joueur j2 = gameService.getJoueur(partie.getIdJ2());
            List<Coup> coups = gameService.getCoupsPartie(partie.getId());

            StringBuilder sb = new StringBuilder();
            sb.append(partie.getIdJ1()).append("\n");
            sb.append(partie.getIdJ2()).append("\n");
            sb.append(j1.getScore()).append("\n");
            sb.append(j2.getScore()).append("\n");
            sb.append(coups.size()).append("\n");

            for (Coup coup : coups) {
                int colJ1 = coup.getNumColonneJ1();
                int colJ2 = coup.getNumColonneJ2();
                sb.append(colJ1).append(":").append(colJ2).append("\n");
            }

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(sb.toString());
                afficherFenetreSimple("Succès", "Partie enregistrée dans: " + file.getName());
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
            afficherFenetreSimple("Erreur", "Erreur lors de l'enregistrement du fichier.");
        }
    }

    private void importerPartie() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Importer une partie");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers texte", "*.txt"));

        File file = fileChooser.showOpenDialog(stage);
        if (file == null) return;

        GestionModel gm = new GestionModel();
        Partie p = gm.lecture(file.getPath());
        if (p == null || p.getCoups() == null) {
            afficherFenetreSimple("Erreur", "Impossible de lire le fichier.");
            return;
        }

        interfaceJeu.dessiner();
        interfaceJeu.jouerCoupsImportes(p.getCoups());
        afficherFenetreSimple("Succès", "Partie importée depuis: " + file.getName());
    }

    private void partieContreOrdi() {
        interfaceJeu.dessinerContreIA();
    }

    private void afficherListeJoueurs() {
        try {
            List<Joueur> joueurs = gameService.getClassement();
            afficherFenetreClassement("Classement par Score", joueurs);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void afficherListeJoueursParties() {
        try {
            List<Joueur> joueurs = gameService.getClassement();
            StringBuilder sb = new StringBuilder();
            for (Joueur j : joueurs) {
                int parties = gameService.getNombrePartiesJouees(j.getId());
                sb.append(j.getNom()).append(" - ").append(parties).append(" parties\n");
            }
            afficherFenetreSimple("Classement par Parties", sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void afficherFenetreClassement(String titre, List<Joueur> joueurs) {
        Stage stage = new Stage();
        stage.setTitle(titre);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        grid.add(new Label("Rang"), 0, 0);
        grid.add(new Label("Nom"), 1, 0);
        grid.add(new Label("Score"), 2, 0);

        int row = 1;
        for (Joueur j : joueurs) {
            grid.add(new Label(String.valueOf(row)), 0, row);
            grid.add(new Label(j.getNom()), 1, row);
            grid.add(new Label(String.valueOf(j.getScore())), 2, row);
            row++;
        }

        stage.setScene(new Scene(grid, 300, 200 + row * 25));
        stage.show();
    }

    private void afficherFenetreSimple(String titre, String contenu) {
        Stage stage = new Stage();
        stage.setTitle(titre);
        VBox vbox = new VBox(new Label(contenu));
        vbox.setPadding(new Insets(20));
        stage.setScene(new Scene(vbox, 800, 500));
        stage.show();
    }

    private void detailsJoueur() {
        
    }

    private void historiqueJoueur() {
        try {
            List<Joueur> joueurs = gameService.getClassement();
            if (joueurs.isEmpty()) {
                afficherFenetreSimple("Historique", "Aucun joueur trouve.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            for (Joueur j : joueurs) {
                List<Partie> parties = gameService.getHistoriqueJoueur(j.getId());
                sb.append("=== ").append(j.getNom()).append(" (Score: ").append(j.getScore()).append(") ===\n");
                if (parties.isEmpty()) {
                    sb.append("Aucune partie\n\n");
                } else {
                    for (Partie p : parties) {
                        Joueur j1 = gameService.getJoueur(p.getIdJ1());
                        Joueur j2 = gameService.getJoueur(p.getIdJ2());
                        String opponent = (p.getIdJ1() == j.getId()) ? j2.getNom() : j1.getNom();
                        sb.append("Date: ").append(p.getDatePartie()).append(" | Adversaire: ").append(opponent).append("\n");
                    }
                    sb.append("\n");
                }
            }
            afficherFenetreSimple("Historique des Joueurs", sb.toString());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void gameController() {
        VBox menuOnly = new VBox(menuBar);
        menuOnly.setSpacing(0);
        interfaceJeu.setMenu(menuOnly);
        interfaceJeu.afficherMenu(menuOnly);
    }

    public BorderPane getRoot() {
        return root;
    }

    public InterfaceJeuPuissance getInterfaceJeu() {
        return interfaceJeu;
    }
}