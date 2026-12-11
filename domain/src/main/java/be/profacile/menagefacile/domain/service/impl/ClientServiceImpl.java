package be.profacile.menagefacile.domain.service.impl;

import static be.profacile.menagefacile.domain.service.impl.ReglesMetier.*;

import be.profacile.menagefacile.domain.exception.*;
import be.profacile.menagefacile.domain.model.*;
import be.profacile.menagefacile.domain.model.Client;
import be.profacile.menagefacile.domain.repository.ClientRepository;
import be.profacile.menagefacile.domain.service.ClientService;

import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;

/** Service transactionnel des cas d’utilisation UML. */
@org.springframework.stereotype.Service
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {
    private final ClientRepository clients;

    public ClientServiceImpl(ClientRepository clients) {
        this.clients = clients;
    }

    // UML : UC profil client / spécialisation Utilisateur.
    @Override
    public Client consulterMonProfil(String emailAuthentifie) {
        var client =
                clients.findByEmail(identite(emailAuthentifie))
                        .orElseThrow(() -> new AccesInterditException("Client requis"));
        return client;
    }
}
