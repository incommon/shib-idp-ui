package edu.internet2.tier.shibboleth.admin.ui.controller;

import edu.internet2.tier.shibboleth.admin.ui.configuration.CustomPropertiesConfiguration;
import edu.internet2.tier.shibboleth.admin.ui.domain.AttributeBundle;
import edu.internet2.tier.shibboleth.admin.ui.exception.ObjectIdExistsException;
import edu.internet2.tier.shibboleth.admin.ui.exception.PersistentEntityNotFound;
import edu.internet2.tier.shibboleth.admin.ui.service.AttributeBundleService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.tags.Tags;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@RestController
@RequestMapping("/api/custom/entity/bundles")
@Slf4j
@Tags(value = { @Tag(name = "bundles") })
public class AttributeBundleController {
    @Autowired AttributeBundleService attributeBundleService;

    @Autowired CustomPropertiesConfiguration customPropertiesConfiguration;

    @Secured("ROLE_ADMIN")
    @PostMapping
    @Transactional
    public ResponseEntity<?> create(@RequestBody AttributeBundle bundle) throws ObjectIdExistsException {
        AttributeBundle result = attributeBundleService.create(bundle);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{resourceId}")
    @Transactional
    public ResponseEntity<?> delete(@PathVariable String resourceId) throws PersistentEntityNotFound {
        attributeBundleService.deleteDefinition(resourceId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ResponseEntity<?> getAll() {
        return ResponseEntity.ok(attributeBundleService.findAll());
    }

    @GetMapping("/{resourceId}")
    @Transactional(readOnly = true)
    public ResponseEntity<?> getOne(@PathVariable String resourceId) throws PersistentEntityNotFound {
        return ResponseEntity.ok(attributeBundleService.findByResourceId(resourceId));
    }

    @Secured("ROLE_ADMIN")
    @PutMapping
    @Transactional
    public ResponseEntity<?> update(@RequestBody AttributeBundle bundle) throws PersistentEntityNotFound {
        AttributeBundle result = attributeBundleService.updateBundle(bundle);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/bundle_schema")
    public ResponseEntity<?> getBundleSchema() {
        HashMap<String, Object> result = new HashMap<>();
        result.put("type", "object");
        result.put("required", new String[] { "name" });
        HashMap<String, Object> props = new HashMap<>();
        HashMap<String, Object> nameMap = new HashMap<>();
        nameMap.put("type", "string");
        nameMap.put("title", "label.bundle-name");
        nameMap.put("description", "tooltip.bundle-name");
        nameMap.put("minLength", 1);
        nameMap.put("maxLength", 255);
        props.put("name", nameMap);
        HashMap<String, Object> attributesMap = new HashMap<>();
        attributesMap.put("type", "array");
        attributesMap.put("title", "label.attributes");
        attributesMap.put("description", "Attribute table - select the attributes you want to bundle (default unchecked)");
        attributesMap.put("uniqueItems", true);
        HashMap<String, Object> itemsMap = new HashMap<>();
        itemsMap.put("type", "string");
        itemsMap.put("enum", getAttributeNames());
        attributesMap.put("items", itemsMap);
        props.put("attributeNames", attributesMap);
        result.put("properties", props);
        return ResponseEntity.ok(result);
    }

    private List<String> getAttributeNames() {
        List<String> resultNames = new ArrayList<>();
        customPropertiesConfiguration.getAttributes().forEach(map -> resultNames.add(map.get("name")));
        return resultNames;
    }
}