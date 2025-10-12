//package greta.cda.ihm;
//
//import com.toedter.calendar.JDateChooser;
//import fr.cda.helper.DateString;
//import fr.cda.modeles.Emprunteur;
//import fr.cda.modeles.Mediatheque;
//
//public class GUIAjoutInscrit implements FormulaireInt {
//
//    private GUISite formPP;
//    private Mediatheque m;
//
//    public GUIAjoutInscrit(GUISite formPP, Mediatheque m) {
//        this.formPP = formPP;
//        this.m = m;
//
//        Formulaire form = new Formulaire("Ajout Emprunteur", this, 320, 300);
//
//        // --- Nom ---
//        form.setPosition(20, 20);
//        form.addLabel("Nom :");
//        form.addText("NOM", "", true, "");
//
//        // --- Prénom ---
//        form.setPosition(20, 60);
//        form.addLabel("Prénom :");
//        form.addText("PRENOM", "", true, "");
//
//        // --- Date de naissance ---
//        form.setPosition(20, 100);
//        form.addLabel("Date de naissance :");
//        JDateChooser dateChooser = new JDateChooser();
//        dateChooser.setDateFormatString("dd/MM/yyyy");
//        // On enregistre le composant dans la hashtable pour le récupérer dans submit
//        form.elements.put("DATE", dateChooser);
//        form.addPanel(dateChooser, 280, 30);
//
//        // --- Zone INFOS ---
//        form.setPosition(20, 160);
//        form.addZoneText("INFOS", "Informations", false, "", 280, 40);
//
//        // --- Boutons ---
//        form.setPosition(20, 210);
//        form.addButton("VALIDER", "Valider");
//        form.addButton("ANNULER", "Annuler");
//
//        // Affichage du formulaire
//        form.afficher();
//    }
//
//    @Override
//    public void submit(Formulaire form, String nom) {
//        if (nom.equals("VALIDER")) {
//            String nomEmpr = form.getValeurChamp("NOM");
//            String prenom = form.getValeurChamp("PRENOM");
//            JDateChooser dateChooser = (JDateChooser) form.elements.get("DATE");
//            String dateNaiss = DateString.dateToString(dateChooser.getDate());
//
//            if (nomEmpr.isEmpty() || prenom.isEmpty() || dateNaiss == null) {
//                form.setValeurChamp("INFOS", "Veuillez remplir tous les champs.");
//                return;
//            }
//
//            Emprunteur e = new Emprunteur(nomEmpr,prenom,dateNaiss,null);
//            // Ajouter l'emprunteur à la médiathèque
//            m.ajouterInscrit(e);
//
//            form.setValeurChamp("INFOS", "Emprunteur ajouté !");
//            form.setValeurChamp("NOM", "");
//            form.setValeurChamp("PRENOM", "");
//            dateChooser.setDate(null); // réinitialise la date
//        }
//
//        if (nom.equals("ANNULER")) {
//            form.fermer();
//        }
//    }
//}
