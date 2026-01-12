package ma.projet.restclient.entities;

import org.simpleframework.xml.ElementList;
import org.simpleframework.xml.Root;

import java.util.List;

/*
    Classe utilisée uniquement pour les réponses XML
    contenant plusieurs comptes
*/

@Root(name = "List", strict = false)
public class CompteList {
    @ElementList(entry = "item", inline = true)
    private List<Compte> comptes;
    public List<Compte> getComptes() {
        return comptes;
    }
    public void setComptes(List<Compte> comptes) {
        this.comptes = comptes;
    }
}
