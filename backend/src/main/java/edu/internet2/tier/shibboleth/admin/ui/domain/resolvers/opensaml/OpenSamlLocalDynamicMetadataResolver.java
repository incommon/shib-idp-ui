package edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.opensaml;

import net.shibboleth.shared.component.ComponentInitializationException;
import net.shibboleth.shared.xml.ParserPool;
import org.apache.lucene.index.IndexWriter;
import org.opensaml.core.xml.XMLObject;
import org.opensaml.core.xml.persist.XMLObjectLoadSaveManager;
import org.opensaml.saml.metadata.resolver.impl.LocalDynamicMetadataResolver;

import javax.annotation.Nonnull;

public class OpenSamlLocalDynamicMetadataResolver extends LocalDynamicMetadataResolver {
    private IndexWriter indexWriter;
    private edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.LocalDynamicMetadataResolver sourceResolver;
    private OpenSamlMetadataResolverDelegate delegate;

    public OpenSamlLocalDynamicMetadataResolver(ParserPool parserPool,
                                                IndexWriter indexWriter,
                                                edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.LocalDynamicMetadataResolver sourceResolver,
                                                @Nonnull XMLObjectLoadSaveManager<XMLObject> manager) {
        super(manager);
        this.indexWriter = indexWriter;
        this.sourceResolver = sourceResolver;
        this.delegate = new OpenSamlMetadataResolverDelegate();

        this.setId(sourceResolver.getResourceId());

        OpenSamlMetadataResolverConstructorHelper.updateOpenSamlMetadataResolverFromDynamicMetadataResolverAttributes(
                this, sourceResolver.getDynamicMetadataResolverAttributes(), parserPool);

        //TODO: Where do these refs get used in OpenSAML land?
        // sourceResolver.getSourceKeyGeneratorRef();
        // sourceResolver.getSourceManagerRef();
    }

    @Override
    protected void initMetadataResolver() throws ComponentInitializationException {
        if (sourceResolver.getDoInitialization()) {
            super.initMetadataResolver();

            delegate.addIndexedDescriptorsFromBackingStore(this.getBackingStore(),
                    this.sourceResolver.getResourceId(),
                    indexWriter);
        }
    }

    public void refresh() throws ComponentInitializationException {
        delegate.addIndexedDescriptorsFromBackingStore(this.getBackingStore(),
                                                       this.sourceResolver.getResourceId(),
                                                       indexWriter);
    }
}