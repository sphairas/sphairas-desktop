package org.thespheres.betula.services.ws.api;

import java.net.Socket;
import java.security.Principal;
import java.security.PrivateKey;
import java.security.cert.X509Certificate;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.net.ssl.X509KeyManager;
import javax.security.auth.x500.X500Principal;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import org.junit.Test;

public class AliasSelectorKeyMangerTest {

    private static final Principal TRUSTED_ISSUER = new X500Principal("CN=Trusted");
    private static final String[] RSA = {"RSA"};

    @Test
    public void selectsConfiguredAliasWithExtendedManager() {
        AliasSelectorKeyManger selector = new AliasSelectorKeyManger(new ExtendedManager(), "requested");
        assertEquals("requested", selector.chooseEngineClientAlias(RSA, new Principal[]{TRUSTED_ISSUER}, null));
    }

    @Test
    public void rejectsUnavailableAliasOrKeyTypes() {
        AliasSelectorKeyManger selector = new AliasSelectorKeyManger(new ExtendedManager(), "requested");
        assertNull(selector.chooseEngineClientAlias(RSA, new Principal[]{new X500Principal("CN=Other")}, null));
        assertNull(selector.chooseEngineClientAlias(new String[]{"EC"}, new Principal[]{TRUSTED_ISSUER}, null));
        assertNull(selector.chooseEngineClientAlias(null, new Principal[]{TRUSTED_ISSUER}, null));
    }

    @Test
    public void delegatesWhenAliasIsNotConfigured() {
        AliasSelectorKeyManger extended = new AliasSelectorKeyManger(new ExtendedManager(), null);
        AliasSelectorKeyManger basic = new AliasSelectorKeyManger(new BasicManager(), null);
        assertEquals("engine-default", extended.chooseEngineClientAlias(RSA, null, null));
        assertEquals("socket-default", basic.chooseEngineClientAlias(RSA, null, null));
    }

    private static class BasicManager implements X509KeyManager {

        @Override
        public String[] getClientAliases(String keyType, Principal[] issuers) {
            if ("RSA".equals(keyType) && issuers != null && issuers.length == 1
                    && TRUSTED_ISSUER.equals(issuers[0])) {
                return new String[]{"requested", "another"};
            }
            return null;
        }

        @Override
        public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
            return "socket-default";
        }

        @Override
        public String[] getServerAliases(String keyType, Principal[] issuers) {
            return null;
        }

        @Override
        public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
            return null;
        }

        @Override
        public X509Certificate[] getCertificateChain(String alias) {
            return null;
        }

        @Override
        public PrivateKey getPrivateKey(String alias) {
            return null;
        }
    }

    private static class ExtendedManager extends X509ExtendedKeyManager {

        private final BasicManager delegate = new BasicManager();

        @Override
        public String chooseEngineClientAlias(String[] keyTypes, Principal[] issuers, SSLEngine engine) {
            return "engine-default";
        }

        @Override
        public String[] getClientAliases(String keyType, Principal[] issuers) {
            return delegate.getClientAliases(keyType, issuers);
        }

        @Override
        public String chooseClientAlias(String[] keyTypes, Principal[] issuers, Socket socket) {
            return delegate.chooseClientAlias(keyTypes, issuers, socket);
        }

        @Override
        public String[] getServerAliases(String keyType, Principal[] issuers) {
            return null;
        }

        @Override
        public String chooseServerAlias(String keyType, Principal[] issuers, Socket socket) {
            return null;
        }

        @Override
        public X509Certificate[] getCertificateChain(String alias) {
            return null;
        }

        @Override
        public PrivateKey getPrivateKey(String alias) {
            return null;
        }
    }
}
