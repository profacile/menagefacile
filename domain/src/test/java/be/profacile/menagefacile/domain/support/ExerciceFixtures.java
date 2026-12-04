package be.profacile.menagefacile.domain.support;

import be.profacile.menagefacile.domain.model.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Fixtures fictives et vérification des effets, sans implémenter les services. */
public final class ExerciceFixtures {
    private ExerciceFixtures() {
    }
    public static final String EMAIL="compte@example.invalid";
    public static <T> T id(T entity,long value) {
        try {
            Class<?> type=entity.getClass();
            while(type!=null){
                try{
                    var f=type.getDeclaredField("id");
                    f.setAccessible(true);
                    f.set(entity,value);
                    return entity;
                }
                catch(NoSuchFieldException e){
                    type=type.getSuperclass();
                }
            }
            throw new IllegalStateException("Identifiant absent");
        }
        catch(IllegalAccessException e){
            throw new IllegalStateException(e);
        }
    }
    public static <T> void echo(org.springframework.data.jpa.repository.JpaRepository<T,Long> repo) {
        when(repo.save(any())).thenAnswer(i->i.getArgument(0));
        when(repo.saveAndFlush(any())).thenAnswer(i->i.getArgument(0));
    }
    public static void sansEcriture(Object repo) {
        assertFalse(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")||i.getMethod().getName().startsWith("delete")),"Un refus ne doit pas écrire en base");
    }
    public static void avecEcriture(Object repo) {
        assertTrue(mockingDetails(repo).getInvocations().stream().anyMatch(i->i.getMethod().getName().startsWith("save")),"L’action doit être persistée");
    }
    public static Client client(){
        var c=id(new Client(),10);
        c.setEmail(EMAIL);
        c.setNom("Client fictif");
        c.setPrenom("Exemple");
        c.setRole(RoleUtilisateur.CLIENT);
        return c;
    }
    public static AideDomicile aide(){
        var a=id(new AideDomicile(),10);
        a.setEmail(EMAIL);
        a.setNom("Aide fictive");
        a.setPrenom("Exemple");
        a.setStatutCompte(StatutCompte.VALIDEE);
        a.setRole(RoleUtilisateur.AIDE_DOMICILE);
        return a;
    }
    public static Administrateur admin(){
        var a=id(new Administrateur(),1);
        a.setEmail(EMAIL);
        a.setRole(RoleUtilisateur.ADMINISTRATEUR);
        return a;
    }
    public static Adresse adresse(){
        var a=id(new Adresse(),2);
        a.setRue("Rue fictive");
        a.setVille("Bruxelles");
        a.setCodePostal("1000");
        a.setTypeLogement(TypeLogement.APPARTEMENT);
        a.setSurfaceM2(50);
        a.setNbPieces(2);
        a.setClient(client());
        return a;
    }
    public static be.profacile.menagefacile.domain.model.Service serviceMenage(){
        var s=id(new be.profacile.menagefacile.domain.model.Service(),3);
        s.setLibelle("Ménage");
        s.setTarifIndicatif(BigDecimal.TEN);
        s.setDureeMinHeures(2);
        return s;
    }
    public static Reservation reservation(){
        var r=new Reservation();
        r.setDateDebut(LocalDate.now().plusDays(3));
        r.setCreneau(LocalTime.of(10,0));
        r.setDureeHeures(2);
        r.setFrequence(Frequence.UNE_FOIS);
        r.setMemeAide(false);
        r.setClient(client());
        r.setAdresse(adresse());
        r.setService(serviceMenage());
        return r;
    }
    public static Prestation prestation(){
        var p=id(new Prestation(),1);
        p.setReservation(reservation());
        p.setDate(LocalDate.now().plusDays(3));
        p.setHeureDebutPrevue(LocalTime.of(10,0));
        p.setDureeHeures(2);
        p.setStatut(StatutPrestation.DEMANDEE);
        return p;
    }
}
