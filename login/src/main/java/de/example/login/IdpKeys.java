package de.example.login;

import dev.meak.auth.LocalJavaKeyStoreKeyProvider;
import dev.meak.context.Component;

/** Eigener Schluesselspeicher des IdP (nicht der Schluessel der Client-Anwendungen). */
@Component
class IdpKeys extends LocalJavaKeyStoreKeyProvider {
    IdpKeys() {
        super(System.getenv("IDP_KEYSTORE"), System.getenv("IDP_KEYSTORE_PASSWORD"), System.getenv("IDP_KEYSTORE_PASSWORD"));
    }
}
