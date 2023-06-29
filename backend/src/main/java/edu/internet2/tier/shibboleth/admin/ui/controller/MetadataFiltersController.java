package edu.internet2.tier.shibboleth.admin.ui.controller;

import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEvent;
import edu.internet2.tier.shibboleth.admin.ui.domain.beacon.BeaconEventType;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilter;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.EntityAttributesFilterTarget;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.ITargetable;
import edu.internet2.tier.shibboleth.admin.ui.domain.filters.MetadataFilter;
import edu.internet2.tier.shibboleth.admin.ui.domain.resolvers.MetadataResolver;
import edu.internet2.tier.shibboleth.admin.ui.repository.FilterRepository;
import edu.internet2.tier.shibboleth.admin.ui.repository.MetadataResolverRepository;
import edu.internet2.tier.shibboleth.admin.ui.security.service.IGroupService;
import edu.internet2.tier.shibboleth.admin.ui.security.service.UserService;
import edu.internet2.tier.shibboleth.admin.ui.service.IBeaconDataService;
import edu.internet2.tier.shibboleth.admin.ui.service.MetadataResolverService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import net.shibboleth.utilities.java.support.component.ComponentInitializationException;
import net.shibboleth.utilities.java.support.scripting.EvaluableScript;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import javax.script.ScriptException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestController
@RequestMapping("/api/MetadataResolvers/{metadataResolverId}")
@Tags(value = {@Tag(name = "metadata filters")})
public class MetadataFiltersController {
    private static final Supplier<HttpClientErrorException> HTTP_400_BAD_REQUEST_EXCEPTION = () -> new HttpClientErrorException(BAD_REQUEST);
    private static final Supplier<HttpClientErrorException> HTTP_404_CLIENT_ERROR_EXCEPTION = () -> new HttpClientErrorException(NOT_FOUND);

    @Autowired
    private IBeaconDataService beaconDataService;

    @Autowired
    org.opensaml.saml.metadata.resolver.MetadataResolver chainingMetadataResolver;

    @Autowired
    private FilterRepository filterRepository;

    @Autowired
    private IGroupService groupService;

    @Autowired
    private MetadataResolverService metadataResolverService;

    @Autowired
    private MetadataResolverRepository repository;

    @Autowired
    private UserService userService;

    @PostMapping("/Filters")
    @Transactional
    public ResponseEntity<?> create(@PathVariable String metadataResolverId, @RequestBody MetadataFilter newFilter) throws ScriptException {
        MetadataResolver metadataResolver = findResolverOrThrowHttp404(metadataResolverId);
        validateFilterTargetsOrThrowHttp400(newFilter);
        validateScriptFilterOrThrowScriptException(newFilter);

        metadataResolver.addFilter(newFilter);
        MetadataResolver persistedMr = repository.save(metadataResolver);

        // we reload the filters here after save - this shouldn't actually throw an exception since we have validated previously
        reloadFiltersAndHandleScriptException(persistedMr.getResourceId());

        MetadataFilter persistedFilter = newlyPersistedFilter(persistedMr.getMetadataFilters().stream(), newFilter.getResourceId());
        beaconDataService.addBeaconEvent(new BeaconEvent(BeaconEventType.METADATA_FILTER_CREATED));
        return ResponseEntity.created(getResourceUriFor(persistedMr, newFilter.getResourceId())).body(persistedFilter);
    }

    @DeleteMapping("/Filters/{resourceId}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable String metadataResolverId, @PathVariable String resourceId) {

        MetadataResolver resolver = findResolverOrThrowHttp404(metadataResolverId);
        MetadataFilter filterToDelete = findFilterOrThrowHttp404(resourceId);

        //TODO: consider implementing delete of filter directly from RDBMS via FilterRepository
        //This is currently the only way to correctly delete and manage resolver-filter relationship
        //Until we implement a bi-directional relationship between them which turns out to be a much larger
        //change that we need to make in the entire code base
        List<MetadataFilter> updatedFilters = new ArrayList<>(resolver.getMetadataFilters());
        boolean removed = updatedFilters.removeIf(f -> f.getResourceId().equals(resourceId));
        if (!removed) {
            throw HTTP_404_CLIENT_ERROR_EXCEPTION.get();
        }
        resolver.setMetadataFilters(updatedFilters);
        //To support envers versioning from MetadataResolver side
        resolver.markAsModified();
        repository.save(resolver);
        filterRepository.delete(filterToDelete);

        //TODO: do we need to reload filters here?!?
        //metadataResolverService.reloadFilters(persistedMr.getName());

        beaconDataService.addBeaconEvent(new BeaconEvent(BeaconEventType.METADATA_FILTER_REMOVED));
        return ResponseEntity.noContent().build();
    }

    private MetadataFilter findFilterOrThrowHttp404(String filterResourceId) {
        MetadataFilter filter = filterRepository.findByResourceId(filterResourceId);
        if (filter == null) {
            throw HTTP_404_CLIENT_ERROR_EXCEPTION.get();
        }
        return filter;
    }

    private MetadataResolver findResolverOrThrowHttp404(String resolverResourceId) {
        MetadataResolver resolver = repository.findByResourceId(resolverResourceId);
        if (resolver == null) {
            throw HTTP_404_CLIENT_ERROR_EXCEPTION.get();
        }
        return resolver;
    }

    @GetMapping("/Filters")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll(@PathVariable String metadataResolverId) {
        MetadataResolver resolver = findResolverOrThrowHttp404(metadataResolverId);
        return ResponseEntity.ok(resolver.getMetadataFilters());
    }

    @GetMapping("/Filters/{resourceId}")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getOne(@PathVariable String metadataResolverId, @PathVariable String resourceId) {
        findResolverOrThrowHttp404(metadataResolverId);
        return ResponseEntity.ok(findFilterOrThrowHttp404(resourceId));
    }

    private static URI getResourceUriFor(MetadataResolver mr, String filterResourceId) {
        return ServletUriComponentsBuilder
                        .fromCurrentServletMapping().path("/api/MetadataResolvers/")
                        .pathSegment(mr.getResourceId())
                        .pathSegment("Filters")
                        .pathSegment(filterResourceId)
                        .build()
                        .toUri();
    }

    private MetadataFilter newlyPersistedFilter(Stream<MetadataFilter> filters, final String filterResourceId) {
        MetadataFilter persistedFilter = filters
                        .filter(f -> f.getResourceId().equals(filterResourceId))
                        .collect(toList()).get(0);

        return persistedFilter;
    }

    @ExceptionHandler
    public ResponseEntity<?> notFoundHandler(HttpClientErrorException ex) {
        switch (HttpStatus.resolve(ex.getStatusCode().value())) {
        case NOT_FOUND:
            return ResponseEntity.notFound().build();
        case BAD_REQUEST:
            return ResponseEntity.badRequest().build();
        default:
            throw ex;
        }
    }

    private void reloadFiltersAndHandleScriptException(String resolverResourceId) {
        try {
            metadataResolverService.reloadFilters(resolverResourceId);
        } catch (Throwable ex) {
            //explicitly mark transaction for rollback when we get ScriptException as we call reloadFilters
            //after persistence call. Then re-throw the exception
            //to let RestControllerSupport advice return proper 400 error message
            if (ex instanceof ScriptException) {
                TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
                throw ex;
            }
        }
    }

    @PutMapping("/Filters/{resourceId}")
    @Transactional
    public ResponseEntity<?> update(@PathVariable String metadataResolverId, @PathVariable String resourceId, @RequestBody MetadataFilter updatedFilter) throws ScriptException {
        MetadataResolver metadataResolver = findResolverOrThrowHttp404(metadataResolverId);

        //Now we operate directly on the filter attached to MetadataResolver,
        //Instead of fetching filter separately, to accommodate correct envers versioning with uni-directional one-to-many
        Optional<MetadataFilter> filterTobeUpdatedOptional = metadataResolver.getMetadataFilters()
                        .stream()
                        .filter(it -> it.getResourceId().equals(resourceId))
                        .findFirst();
        if (filterTobeUpdatedOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        MetadataFilter filterTobeUpdated = filterTobeUpdatedOptional.get();
        if (!resourceId.equals(updatedFilter.getResourceId())) {
            return new ResponseEntity<Void>(HttpStatus.CONFLICT);
        }

        // Verify we're the only one attempting to update the filter
        if (updatedFilter.getVersion() != filterTobeUpdated.getVersion()) {
            return new ResponseEntity<Void>(HttpStatus.CONFLICT);
        }

        // perform validation if necessary on the entity ids (if the filter is the right configuration to need such a check)
        validateFilterTargetsOrThrowHttp400(updatedFilter);

        filterTobeUpdated.setName(updatedFilter.getName());
        filterTobeUpdated.setFilterEnabled(updatedFilter.isFilterEnabled());
        updatedFilter.updateConcreteFilterTypeData(filterTobeUpdated);

        validateScriptFilterOrThrowScriptException(filterTobeUpdated);
        MetadataFilter persistedFilter = filterRepository.save(filterTobeUpdated);

        //To support envers versioning from MetadataResolver side
        metadataResolver.markAsModified();
        repository.save(metadataResolver);

        // TODO: do we need to reload filters here? We shouldnt throw a script exception here now - we check above...
        reloadFiltersAndHandleScriptException(metadataResolver.getResourceId());
        beaconDataService.addBeaconEvent(new BeaconEvent(BeaconEventType.METADATA_FILTER_MODIFIED));
        return ResponseEntity.ok().body(persistedFilter);
    }

    /**
     * If the filter is "Targetable" AND the target is "ENTITY" THEN check each of the values (which are entityIds)
     */
    private void validateFilterTargetsOrThrowHttp400(MetadataFilter createdFilter) {
        if (createdFilter instanceof ITargetable){
            ITargetable filter = (ITargetable) createdFilter;
            if (filter.getTarget() != null && "ENTITY".equals(filter.getTarget().getTargetTypeValue())) {
                for (String entityId : filter.getTarget().getValue()) {
                    if (!groupService.doesStringMatchGroupPattern(userService.getCurrentUser().getGroupId(), entityId)) {
                        throw HTTP_400_BAD_REQUEST_EXCEPTION.get();
                    }
                }
            }
        }
    }

    private void validateScriptFilterOrThrowScriptException(MetadataFilter metadataFilter) throws ScriptException {
        if (!(metadataFilter instanceof EntityAttributesFilter)) {
            return;
        }
        if (EntityAttributesFilterTarget.EntityAttributesFilterTargetType.CONDITION_SCRIPT != ((EntityAttributesFilter) metadataFilter).getEntityAttributesFilterTarget().getEntityAttributesFilterTargetType()) {
            return;
        } try {
            EntityAttributesFilter entityAttributesFilter = (EntityAttributesFilter) metadataFilter;
            EvaluableScript es = new EvaluableScript();
            es.setScript(entityAttributesFilter.getEntityAttributesFilterTarget().getValue().get(0));
            es.initialize();
        }
        catch (Exception ex) {
            if (ex instanceof ComponentInitializationException) {
                throw new ScriptException(ex);
            }
        }
    }
}