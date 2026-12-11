package champollion;

import java.util.Date;

public class Intervention {
    private final Salle lieu;
    private final UE matiere;
    private final Enseignant intervenant;
    private Date debut;
    private int duree;
    private boolean annulee = false;
    private int heureDebut;
    private TypeIntervention type;

    public Intervention(Salle lieu, UE matiere, Enseignant intervenant, Date debut, int duree, int heureDebut, TypeIntervention type) {
        this.lieu = lieu;
        this.matiere = matiere;
        this.intervenant = intervenant;
        this.debut = debut;
        this.duree = duree;
        this.heureDebut = heureDebut;
        this.type = type;
        this.annulee = false;
    }

    public Salle getLieu() {
        return lieu;
    }

    public UE getMatiere() {
        return matiere;
    }

    public Enseignant getIntervenant() {
        return intervenant;
    }

    public Date getDebut() {
        return debut;
    }

    public int getDuree() {
        return duree;
    }

    public int getHeureDebut() {
        return heureDebut;
    }

    public TypeIntervention getType() {
        return type;
    }

    public boolean isAnnulee() {
        return annulee;
    }

    public void annuler() {
        this.annulee = true;
    }
}
