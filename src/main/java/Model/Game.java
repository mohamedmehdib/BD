package Model;

public class Game {
	    private int[][] grille;
	    private  int nbLigne = 6;
	    private  int nbColonne = 7;

	    public Game() {
	        grille = new int[nbLigne][nbColonne];
	    }

	    public int getLigneVideByColonne(int col) throws ColonneInvalideException {
	        if (col < 0 || col >= nbColonne) {
	            throw new ColonneInvalideException("Colonne invalide !");
	        }

	        for (int i = nbLigne - 1; i >= 0; i--) {
	            if (grille[i][col] == 0) {
	                return i;
	            }
	        }
	        throw new ColonneInvalideException("Colonne pleine !");
	    }

	    public void setCoup(int ligne, int col, int joueurId) {
	        grille[ligne][col] = joueurId;
	    }

	    public boolean estFin() {
	        for (int j = 0; j < nbColonne; j++) {
	            if (grille[0][j] == 0) {
	            	return false;
	            }
	        }
	        return true;
	    }

	    public boolean estGagnant(int l, int c, int id) {
	    	  int horizontal = compter(l,c,0,1,id) + compter(l,c,0,-1,id);
	    	    if (horizontal >= 3) return true;

	    	    
	    	    int vertical = compter(l,c,1,0,id);
	    	    if (vertical >= 3) return true;

	    	    
	    	    int diag1 = compter(l,c,1,1,id) + compter(l,c,-1,-1,id);
	    	    if (diag1 >= 3) return true;

	    	    
	    	    int diag2 = compter(l,c,1,-1,id) + compter(l,c,-1,1,id);
	    	    if (diag2 >= 3) return true;
	    	    return false;
	    }

	    private int compter(int l, int c, int dl, int dc, int id) {
	        int count = 0;
	        int i = l + dl;
	        int j = c + dc;

	        while (i >= 0 && i < nbLigne && j >= 0 && j < nbColonne && grille[i][j] == id) {
	            count++;
	            i += dl;
	            j += dc;
	        }
	        return count;
	    }

	    public String toString() {
	    	
	        String s = "\n";
	        for (int i = 0; i < nbLigne; i++) {
	            for (int j = 0; j < nbColonne; j++) {
	                s += grille[i][j] + " ";
	            }
	            s += "\n";
	        }
	        return s;
	    }
	    public  int getNbColonne() { 
	    	return nbColonne; 
	    }

	    public boolean estRemplie() {
	        for (int j = 0; j < 7; j++) {
	            try {
					if (getLigneVideByColonne(j) != -1) {
					    return false;
					}
				} catch (ColonneInvalideException e) {
					e.printStackTrace();
				}
	        }
	        return true;
	    }

	public boolean estColonnePleine(int col) {
	        try {
	            getLigneVideByColonne(col);
	            return false;
	        } catch (ColonneInvalideException e) {
	            return true;
	        }
	    }
}
