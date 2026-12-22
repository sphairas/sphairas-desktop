/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package org.thespheres.betula.schulconnex.imports;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;
import org.openide.util.lookup.ServiceProvider;
import org.thespheres.betula.schulconnex.SchulconnexImportConfiguration;
import org.thespheres.betula.services.implementation.ui.SynchronizedProviderInstance;
import org.thespheres.betula.ui.util.PlatformUtil;
import org.thespheres.betula.xmlimport.ImportTargetFactory;

/**
 *
 * @author boris.heithecker
 */
@ServiceProvider(service = ImportTargetFactory.class)
public class DefaultSchulconnexImportTargetFactory extends SchulconnexImportConfiguration.Factory {

    public static final String SCHULCONNEX_PROPERTIES_FILE = "schulconnex.properties";

    @Override
    protected SchulconnexImportConfiguration doCreateInstance(String provider) throws IOException {
        if (SynchronizedProviderInstance.getInstances().containsKey(provider) && hasSchulconnexProperties(provider)) {
            try {
                return DefaultSchulconnexImports.create(provider, SynchronizedProviderInstance.getInstances().get(provider).getBaseDir().toUri().toURL());
            } catch (Exception ex) {
                PlatformUtil.getCodeNameBaseLogger(DefaultSchulconnexImportTargetFactory.class).log(Level.SEVERE, ex.getLocalizedMessage(), ex);
            }
        }
        return null;
    }

    @Override
    public List<ProviderRef> available(Class<SchulconnexImportConfiguration> subType) {
        return SynchronizedProviderInstance.getInstances().keySet().stream()
                .filter(DefaultSchulconnexImportTargetFactory::hasSchulconnexProperties)
                .map(ProviderRef::new)
                .collect(Collectors.toList());
    }

    static boolean hasSchulconnexProperties(final String provider) {
        final SynchronizedProviderInstance i = SynchronizedProviderInstance.getInstances().get(provider);
        final Path p = i.getBaseDir().resolve(SCHULCONNEX_PROPERTIES_FILE);
        return Files.exists(p);
    }

}
