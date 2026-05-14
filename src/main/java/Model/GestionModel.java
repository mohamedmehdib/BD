package Model;

import java.io.BufferedReader;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.sql.Date;
import java.util.Calendar;

public class GestionModel {
    public void enregistrePartie(Partie p){
        int idJ1;
        int idJ2;
        Date datePartie;
        String date;

        idJ1 = p.getIdJ1();
        idJ2 = p.getIdJ2();
        datePartie = p.getDatePartie();

        Calendar cal = Calendar.getInstance();
        cal.setTime(datePartie);
        date = cal.get(Calendar.YEAR) + " " + (cal.get(Calendar.MONTH) + 1) + " " + cal.get(Calendar.DAY_OF_MONTH);

        try {
            FileOutputStream fos = new FileOutputStream(new File(date + " " + idJ1 + " " + idJ2 + ".txt"));
            BufferedOutputStream bos = new BufferedOutputStream(fos);

            bos.write((idJ1 + "\n").getBytes());
            bos.write((idJ2 + "\n").getBytes());
            String[] coups = p.getCoups();

            bos.write((p.getNbJetonJ1() + "\n").getBytes());
            bos.write((p.getNbJetonJ2() + "\n").getBytes());
            bos.write((coups.length + "\n").getBytes());

            for (int i = 0; i < coups.length; i++) {
                bos.write((coups[i] + "\n").getBytes());
            }

            bos.close();
            fos.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Partie lecture(String n){
        Partie p = new Partie();
        try {
            BufferedReader br = new BufferedReader(new FileReader(n));
            int idJ1 = Integer.parseInt(br.readLine());
            int idJ2 = Integer.parseInt(br.readLine());
            int nbJetonJ1 = Integer.parseInt(br.readLine());
            int nbJetonJ2 = Integer.parseInt(br.readLine());
            int nbCoups = Integer.parseInt(br.readLine());

            String[] coups = new String[nbCoups];
            for (int i = 0; i < nbCoups; i++) {
                coups[i] = br.readLine();
            }
            br.close();

            String fileName = new File(n).getName();
            String baseName = fileName.replace(".txt", "");
            String[] parts = baseName.split(" ");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int day = Integer.parseInt(parts[2]);

            Calendar cal = Calendar.getInstance();
            cal.set(year, month, day, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date date = new Date(cal.getTimeInMillis());

            p.setIdJ1(idJ1);
            p.setIdJ2(idJ2);
            p.setNbJetonJ1(nbJetonJ1);
            p.setNbJetonJ2(nbJetonJ2);
            p.setNbCoups(nbCoups);
            p.setCoups(coups);
            p.setDatePartie(date);
            p.setRoleJoueur(0);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return p;
    }

    public void listFile(String d){

    }
}
