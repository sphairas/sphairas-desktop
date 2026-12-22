package org.thespheres.betula.services.implementation.ui;

import java.nio.file.Path;
import java.util.Map;
import org.thespheres.betula.services.LocalFileProperties;
import org.thespheres.betula.services.WebProvider;
import org.thespheres.betula.services.implementation.ui.impl.SyncedProviderInstance;

/**
 *
 * @author boris.heithecker
 */
public interface SynchronizedProviderInstance {

    public static Map<String, ? extends SynchronizedProviderInstance> getInstances() {
        return SyncedProviderInstance.getInstances();
    }

    public LocalFileProperties findLocalFileProperties();

    public <W extends WebProvider> W findWebProvider(final Class<W> subType);

    public Path getBaseDir();

    public String getProvider();

    public String getServerVersion();

}
