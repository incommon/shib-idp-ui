import React from 'react';
import Button from 'react-bootstrap/Button';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSpinner, faSave, faTrash } from '@fortawesome/free-solid-svg-icons';

import Translate from '../../i18n/components/translate';
import PropertySelector from './PropertySelector';

import Form from 'react-bootstrap/Form';
import { useTranslator } from '../../i18n/hooks';
import { includes, uniqBy } from 'lodash';
import { useGetPropertiesQuery } from '../../store/configurations/PropertyApi';
import { nameUpdated, propertyAdded, propertyRemoved, propertyUpdated, useConfiguration } from '../../store/configurations/ConfigurationSlice';
import { useDispatch } from 'react-redux';
import { PropertyInput } from './PropertyInput';

import { useValidator } from '../../core/hooks/useValidator';

export function ConfigurationForm({ configurations, configuration = {}, loading, onSave, onCancel }) {

    const names = React.useMemo(() => configurations.map(p => p.name), [configurations]);
    const nameList = React.useMemo(() => names.filter(n => n !== configuration.name), [configuration, names]);
    const [touched, setTouched] = React.useState(false);

    const { name, ids, entities } = useConfiguration();
    
    const dispatch = useDispatch();
    const translate = useTranslator();
    const { errors } = useValidator({ name }, {
        name: {
            required: {
                value: true,
                message: translate(`message.name-required`),
            },
            custom: {
                isValid: (value) => !includes(nameList, value),
                message: translate(`message.must-be-unique`),
            }
        }
    });

    const { data: properties = [] } = useGetPropertiesQuery();

    const addProperties = (props) => {
        const selected = Object.values(entities);

        const parsed = props.reduce((coll, prop, idx) => {
            if (prop.isCategory) {
                return [...coll, ...properties.filter(p => p.category === prop.category)];
            } else {
                return [...coll, prop];
            }
        }, []);

        const names = selected.map(p => p.propertyName);

        const filtered = parsed.filter(p => includes(names, p.propertyName) ? false : true);

        const deduped = uniqBy(filtered, (i) => i.propertyName);

        deduped.forEach((p) => dispatch(propertyAdded(p)));
    };

    const saveConfig = ({ name, properties }) => {
        const parsed = properties.map(p => ({
            propertyName: p.propertyName,
            propertyValue: p.propertyValue,
            configFile: p.configFile,
            category: p.category,
            displayType: p.displayType
        }));
        onSave({
            name,
            properties: parsed
        });
    };

    const translator = useTranslator();
    const remove = React.useCallback((id) => dispatch(propertyRemoved(id)), [dispatch]);

    const updateValue = React.useCallback(({ id, propertyValue }) => {
        dispatch(propertyUpdated({ id, changes: { propertyValue } }))
    }, [dispatch]);

    return (<>
        <div className="container-fluid">
            <div className="d-flex justify-content-end align-items-center">
                <React.Fragment>
                    <Button variant="info" className="me-2"
                        type="button"
                        onClick={() => saveConfig({ name, properties: Object.values(entities) })}
                        disabled={ Object.keys(errors).length > 0 || ids.length < 1 || loading}
                        aria-label="Save changes to the metadata source. You will return to the dashboard">
                        <FontAwesomeIcon icon={loading ? faSpinner : faSave} pulse={loading} />&nbsp;
                        <Translate value="action.save">Save</Translate>
                    </Button>
                    <Button variant="secondary"
                        type="button"
                        onClick={() => onCancel()}
                        disabled={loading}
                        aria-label="Cancel changes, go back to dashboard">
                        <Translate value="action.cancel">Cancel</Translate>
                    </Button>
                </React.Fragment>
            </div>
            <hr />
            <Form>
                <div className="row">
                    <div className="col-12 col-lg-5">
                        <Form.Group className="mb-3" controlId="formName">
                            <Form.Label><Translate value="label.configuration-name">Name</Translate></Form.Label>
                            <Form.Control
                                type="text"
                                required
                                placeholder={translator('label.configuration-name-placeholder')}
                                maxLength={255}
                                onChange={ (ev) => dispatch(nameUpdated(ev.target.value)) }
                                value={name}
                                isInvalid={ touched && errors.name }
                                onFocus={() => setTouched(true)} />
                            {touched && errors?.name && <Form.Text className={errors.name ? 'text-danger' : 'text-muted'}>
                                { errors?.name }
                            </Form.Text> }
                        </Form.Group>
                    </div>
                </div>
                <div className="row">
                    <div className="col-12 col-lg-6 order-2">
                        <div className="d-flex align-items-end">
                            <PropertySelector options={properties} properties={Object.values(entities)} onAddProperties={ addProperties } />
                        </div>
                    </div>
                </div>
                <div className="my-4"></div>
                <div className='row'>
                    <div className='col-12'>
                        <div className="table-responsive">
                            <table className='w-100 table align-middle'>
                                <thead>
                                    <tr>
                                        <th><Translate value="label.configuration-property">Property</Translate></th>
                                        <th><Translate value="label.configuration-category">Category</Translate></th>
                                        <th><Translate value="label.configuration-type">Type</Translate></th>
                                        <th><Translate value="label.configuration-value">Value</Translate></th>
                                        <th className="text-end"><Translate value="label.configuration-action">Action</Translate></th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {ids.map((id, idx) => (
                                        <tr key={idx}>
                                            <td>{ entities[id].propertyName }</td>
                                            <td>{ entities[id].category }</td>
                                            <td>{ entities[id].displayType === 'number' ? 'integer' : entities[id].displayType }</td>
                                            <td>
                                                <PropertyInput property={entities[id]} onChange={ updateValue } />
                                            </td>
                                            <td className="text-end">
                                                <Button variant="danger" onClick={() => remove(id)}>
                                                    <FontAwesomeIcon icon={faTrash} size="lg" />
                                                    &nbsp; <Translate value="action.remove">Remove</Translate>
                                                </Button>
                                            </td>
                                        </tr>
                                    ))}
                                    {ids.length === 0 &&
                                    <tr>
                                        <td colSpan="5">
                                            <Translate value="message.properties-none">At least one property is required.</Translate>
                                        </td>
                                    </tr>
                                    }
                                </tbody>
                            </table>
                        </div>
                    </div>
                </div>
            </Form>
        </div>
    </>)
}
