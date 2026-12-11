package champollion;

import java.util.Date;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ChampollionJUnitTest {
	Enseignant untel;
	UE uml, java;
	Salle salle;
	Date date;

	@BeforeEach
	public void setUp() {
		untel = new Enseignant("untel", "untel@gmail.com");
		uml = new UE("UML");
		java = new UE("Programmation en java");
		salle = new Salle("B101", 30);
		date = new Date();
	}

	@Test
	public void testNouvelEnseignantSansService() {
		assertEquals(0, untel.heuresPrevues(),
				"Un nouvel enseignant doit avoir 0 heures prévues");
		assertEquals(0, untel.heuresPrevuesPourUE(uml),
				"Un nouvel enseignant doit avoir 0 heures prévues pour une UE");
		assertTrue(untel.enSousService(),
				"Un nouvel enseignant doit être en sous-service");
	}

	@Test
	public void testAjouteHeures() {
		// 10h TD pour UML
		untel.ajouteEnseignement(uml, 0, 10, 0);

		assertEquals(10, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 10 heures prévues pour l'UE 'uml'");

		// 20h TD pour UML
		untel.ajouteEnseignement(uml, 0, 20, 0);

		assertEquals(10 + 20, untel.heuresPrevuesPourUE(uml),
				"L'enseignant doit maintenant avoir 30 heures prévues pour l'UE 'uml'");
	}

	@Test
	public void testHeuresPrevuesEquivalentTD() {
		untel.ajouteEnseignement(uml, 10, 20, 15);
		untel.ajouteEnseignement(java, 15, 15, 25);

		assertEquals(46, untel.heuresPrevuesPourUE(uml));
		assertEquals(56, untel.heuresPrevuesPourUE(java));
		assertEquals(103, untel.heuresPrevues());
	}

	@Test
	public void testEnSousService() {
		untel.ajouteEnseignement(uml, 0, 191, 0);
		assertTrue(untel.enSousService());

		untel.ajouteEnseignement(uml, 0, 1, 0);
		assertFalse(untel.enSousService());
	}

	@Test
	public void testResteAPlanifierEtAjouteIntervention() {
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));

		untel.ajouteEnseignement(uml, 4, 6, 8);
		untel.ajouteEnseignement(java, 0, 10, 0);

		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(6, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(8, untel.resteAPlanifier(uml, TypeIntervention.TP));

		Intervention cmUml = new Intervention(salle, uml, untel, date, 2, 9, TypeIntervention.CM);
		Intervention tdUml = new Intervention(salle, uml, untel, date, 3, 14, TypeIntervention.TD);
		Intervention tpUml = new Intervention(salle, uml, untel, date, 8, 10, TypeIntervention.TP);
		Intervention tdJava = new Intervention(salle, java, untel, date, 4, 16, TypeIntervention.TD);

		untel.ajouteIntervention(cmUml);
		untel.ajouteIntervention(tdUml);
		untel.ajouteIntervention(tpUml);
		untel.ajouteIntervention(tdJava);

		assertEquals(2, untel.resteAPlanifier(uml, TypeIntervention.CM));
		assertEquals(3, untel.resteAPlanifier(uml, TypeIntervention.TD));
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.TP));
		assertEquals(6, untel.resteAPlanifier(java, TypeIntervention.TD));
	}

	@Test
	public void testInterventionAnnulee() {
		untel.ajouteEnseignement(uml, 4, 0, 0);

		Intervention cm = new Intervention(salle, uml, untel, date, 4, 8, TypeIntervention.CM);
		untel.ajouteIntervention(cm);
		assertEquals(0, untel.resteAPlanifier(uml, TypeIntervention.CM));

		cm.annuler();
		assertTrue(cm.isAnnulee());
		assertEquals(4, untel.resteAPlanifier(uml, TypeIntervention.CM));
	}

	@Test
	public void testAjouteInterventionDepasseServicePrevu() {
		untel.ajouteEnseignement(uml, 2, 0, 0);

		Intervention tropLongue = new Intervention(salle, uml, untel, date, 3, 9, TypeIntervention.CM);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(tropLongue));

		Intervention valide = new Intervention(salle, uml, untel, date, 2, 9, TypeIntervention.CM);
		untel.ajouteIntervention(valide);

		Intervention enTrop = new Intervention(salle, uml, untel, date, 1, 14, TypeIntervention.CM);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(enTrop));

		Intervention ueNonPrevue = new Intervention(salle, java, untel, date, 1, 10, TypeIntervention.TD);
		assertThrows(IllegalArgumentException.class, () -> untel.ajouteIntervention(ueNonPrevue));
	}

	@Test
	public void testAutresClasses() {
		assertEquals("untel", untel.getNom());
		assertEquals("untel@gmail.com", untel.getEmail());

		assertEquals("B101", salle.getIntitule());
		assertEquals(30, salle.getCapacite());

		UE bd = new UE("Bases de données", 10, 20, 15);
		assertEquals("Bases de données", bd.getIntitule());
		assertEquals(10, bd.getHeuresCM());
		assertEquals(20, bd.getHeuresTD());
		assertEquals(15, bd.getHeuresTP());

		ServicePrevu sp = new ServicePrevu(bd, 2, 4, 6);
		assertEquals(bd, sp.getUE());

		Intervention inter = new Intervention(salle, bd, untel, date, 2, 10, TypeIntervention.TD);
		assertEquals(salle, inter.getLieu());
		assertEquals(bd, inter.getMatiere());
		assertEquals(untel, inter.getIntervenant());
		assertEquals(date, inter.getDebut());
		assertEquals(2, inter.getDuree());
		assertEquals(10, inter.getHeureDebut());
		assertEquals(TypeIntervention.TD, inter.getType());
		assertFalse(inter.isAnnulee());
	}

}
