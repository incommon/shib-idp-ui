package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.opensaml;

import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.FileBackedHttpMetadataResolver;
import net.shibboleth.shared.component.ComponentInitializationException;
import net.shibboleth.shared.resolver.ResolverException;
import net.shibboleth.shared.xml.ParserPool;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ClassicHttpResponse;
import org.apache.lucene.index.IndexWriter;
import org.opensaml.saml.metadata.resolver.filter.FilterException;
import org.opensaml.saml.metadata.resolver.filter.MetadataFilterChain;
import org.opensaml.saml.metadata.resolver.impl.FileBackedHTTPMetadataResolver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.File;
import java.time.Duration;
import java.time.Instant;

import static edu.internet2.tier.shibboleth.admin.util.DurationUtility.toPositiveNonZeroDuration;
import static edu.internet2.tier.shibboleth.admin.util.TokenPlaceholderResolvers.placeholderResolverService;

public class OpenSamlFileBackedHTTPMetadataResolver extends FileBackedHTTPMetadataResolver implements Refilterable {
    private static final Logger logger = LoggerFactory.getLogger(OpenSamlFileBackedHTTPMetadataResolver.class);

    private OpenSamlMetadataResolverDelegate delegate;
    private IndexWriter indexWriter;
    private FileBackedHttpMetadataResolver sourceResolver;

    public OpenSamlFileBackedHTTPMetadataResolver(ParserPool parserPool, IndexWriter indexWriter, FileBackedHttpMetadataResolver sourceResolver) throws ResolverException {
        super(HttpClients.createMinimal(), sourceResolver.getMetadataURL(), sourceResolver.getBackingFile());
        this.indexWriter = indexWriter;
        this.sourceResolver = sourceResolver;
        this.delegate = new OpenSamlMetadataResolverDelegate();

        this.setId(sourceResolver.getResourceId());

        OpenSamlMetadataResolverConstructorHelper.updateOpenSamlMetadataResolverFromHttpMetadataResolverAttributes(this,
                        sourceResolver.getHttpMetadataResolverAttributes());
        OpenSamlMetadataResolverConstructorHelper.updateOpenSamlMetadataResolverFromReloadableMetadataResolverAttributes(this,
                        sourceResolver.getReloadableMetadataResolverAttributes(), parserPool);

        this.setBackupFile(placeholderResolverService().resolveValueFromPossibleTokenPlaceholder(sourceResolver.getBackingFile()));
        this.setBackupFileInitNextRefreshDelay(toPositiveNonZeroDuration(
                        placeholderResolverService().resolveValueFromPossibleTokenPlaceholder(sourceResolver.getBackupFileInitNextRefreshDelay()),
                        Duration.ofSeconds(5)));
        if (sourceResolver.getInitializeFromBackupFile() != null) {
            this.setInitializeFromBackupFile(sourceResolver.getInitializeFromBackupFile());
        }

        this.setMetadataFilter(new MetadataFilterChain());

        // TODO: Where does this get set in OpenSAML land?
        // sourceResolver.getMetadataURL();
    }

    // TODO: this is still probably not the best way to do this?
    @Nullable
    @Override
    public Instant getLastRefresh() {
        return null;
    }

    // TODO: this is still probably not the best way to do this?
    @Override
    protected void processConditionalRetrievalHeaders(ClassicHttpResponse response) {
        // let's do nothing 'cause we want to allow a refresh
    }

    @Override
    protected void initMetadataResolver() throws ComponentInitializationException {
        super.initMetadataResolver();
        delegate.addIndexedDescriptorsFromBackingStore(this.getBackingStore(), this.sourceResolver.getResourceId(), indexWriter);
    }

    @Nonnull
    @Override
    protected EntityBackingStore getBackingStore() {
        if (super.getBackingStore() == null) {
            super.setBackingStore(super.createNewBackingStore());
        }
        return super.getBackingStore();
    }

    /**
     * {@inheritDoc}
     */
    public void refilter() {
        try {
            ((BatchEntityBackingStore)this.getBackingStore()).setCachedFilteredMetadata(filterMetadata(getCachedOriginalMetadata()));
        } catch (FilterException e) {
            logger.error("An error occurred while attempting to filter metadata!", e);
        }
    }

    //TODO: This is a band-aid for the negative refresh issue. This override should go away once we figure out
    // why the negative refresh is occurring.
    @Override
    public synchronized void refresh() throws ResolverException {
        // In case a destroy() thread beat this thread into the monitor.
        if (isDestroyed()) {
            return;
        }

        try {

            Instant nowInstant = Instant.ofEpochMilli(System.currentTimeMillis());
            String mdId = getMetadataIdentifier();

            final byte[] mdBytes = fetchMetadata();
            if (mdBytes == null) {
                processCachedMetadata(mdId, nowInstant);
            } else {
                processNewMetadata(mdId, nowInstant, mdBytes);
            }
        } catch (final Throwable t) {
            if (t instanceof Exception) {
                throw new ResolverException((Exception) t);
            } else {
                throw new ResolverException(String.format("Saw an error of type '%s' with message '%s'",
                                                          t.getClass().getName(), t.getMessage()));
            }
        }
    }

    @Override
    public void validateBackupFile(final File backupFile) throws ResolverException {
        // NOPE, not going to validate this because the file reference is likely not to exist on the shibui server nor even be a
        // valid path on the running server. The file is needed for the XML, but we shouldn't be validating it.
    }

    @Override
    protected byte[] fetchMetadata() throws ResolverException {
        // NOPE, we don't need to try and fetch the metadata from either the URI nor the file
        return null;
    }
}