package Model;

import java.util.Random;

public class AgentAI extends Model.Joueur {
    private Random random = new Random();

    public AgentAI(int id, String nom) {
        super(id, nom);
    }

    public int choisirCoup(Game jeu) {
        int colonne;
        do {
            colonne = random.nextInt(7);
        } while (jeu.estColonnePleine(colonne));
        
        
        return colonne;
    }
}
