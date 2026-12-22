package de.example.tickets;

import dev.meak.auth.LocalJavaKeyStoreKeyProvider;
import dev.meak.context.Component;

/** Gemeinsamer Schluessel: Portal und Ticketdienst prüfen dieselben MEAK-Tokens. */
@Component
class SharedKeys extends LocalJavaKeyStoreKeyProvider {
    SharedKeys() {
        super(System.getenv("MEAK_KEYSTORE"), System.getenv("MEAK_KEYSTORE_PASSWORD"), System.getenv("MEAK_KEYSTORE_PASSWORD"));
    }
}
