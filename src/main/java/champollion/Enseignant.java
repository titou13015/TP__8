package champollion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Un enseignant est caractérisé par les informations suivantes : son nom, son adresse email, et son service prévu,
 * et son emploi du temps.
 */
public class Enseignant extends Personne {

    private final Map<UE, ServicePrevu> enseignements = new HashMap<>();
    private final Set<Intervention> interventionsPlanifiees = new HashSet<>();

    public Enseignant(String nom, String email) {
        super(nom, email);
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant en "heures équivalent TD" Pour le calcul : 1 heure
     * de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure de TP vaut 0,75h
     * "équivalent TD"
     *
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevues() {
        double total = 0;
        for (ServicePrevu sp : enseignements.values()) {
            total += sp.getVolumeCM() * 1.5 + sp.getVolumeTD() + sp.getVolumeTP() * 0.75;
        }
        return (int) Math.round(total);
    }

    public boolean enSousService() {
        return heuresPrevues() < 192;
    }

    /**
     * Calcule le nombre total d'heures prévues pour cet enseignant dans l'UE spécifiée en "heures équivalent TD" Pour
     * le calcul : 1 heure de cours magistral vaut 1,5 h "équivalent TD" 1 heure de TD vaut 1h "équivalent TD" 1 heure
     * de TP vaut 0,75h "équivalent TD"
     *
     * @param ue l'UE concernée
     * @return le nombre total d'heures "équivalent TD" prévues pour cet enseignant, arrondi à l'entier le plus proche
     *
     */
    public int heuresPrevuesPourUE(UE ue) {
        ServicePrevu sp = enseignements.get(ue);
        if (sp == null) {
            return 0;
        }
        double total = sp.getVolumeCM() * 1.5 + sp.getVolumeTD() + sp.getVolumeTP() * 0.75;
        return (int) Math.round(total);
    }

    /**
     * Ajoute un enseignement au service prévu pour cet enseignant
     *
     * @param ue l'UE concernée
     * @param volumeCM le volume d'heures de cours magistral
     * @param volumeTD le volume d'heures de TD
     * @param volumeTP le volume d'heures de TP
     */
    public void ajouteEnseignement(UE ue, int volumeCM, int volumeTD, int volumeTP) {
        ServicePrevu sp = enseignements.get(ue);
        if (sp == null) {
            enseignements.put(ue, new ServicePrevu(ue, volumeCM, volumeTD, volumeTP));
        } else {
            sp.ajouteHeures(volumeCM, volumeTD, volumeTP);
        }
    }

    public void ajouteIntervention(Intervention inter) {
        if (inter.getDuree() > resteAPlanifier(inter.getMatiere(), inter.getType())) {
            throw new IllegalArgumentException("Le volume horaire planifié dépasse le service prévu");
        }
        interventionsPlanifiees.add(inter);
    }

    public int resteAPlanifier(UE ue, TypeIntervention type) {
        ServicePrevu sp = enseignements.get(ue);
        int prevues = 0;
        if (sp != null) {
            prevues = switch (type) {
                case CM -> sp.getVolumeCM();
                case TD -> sp.getVolumeTD();
                case TP -> sp.getVolumeTP();
            };
        }
        int planifiees = 0;
        for (Intervention inter : interventionsPlanifiees) {
            if (!inter.isAnnulee() && inter.getMatiere().equals(ue) && inter.getType() == type) {
                planifiees += inter.getDuree();
            }
        }
        return prevues - planifiees;
    }

}
