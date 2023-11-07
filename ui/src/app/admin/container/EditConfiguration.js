import React, { Fragment } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Translate from '../../i18n/components/translate';
import { ConfigurationForm } from '../component/ConfigurationForm';

import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSpinner } from '@fortawesome/free-solid-svg-icons';
import { usePrompt } from '../../core/hooks/usePrompt';
import { useGetConfigurationQuery, useGetConfigurationsQuery, useUpdateConfigurationMutation } from '../../store/configurations/ConfigurationApi';
import { configurationReceived } from '../../store/configurations/ConfigurationSlice';
import { useDispatch } from 'react-redux';

export function EditConfiguration() {
    const navigate = useNavigate();
    const { id } = useParams();
    const dispatch = useDispatch();

    const { data: configuration = {}, isFetching: loadingDetail, isSuccess: loaded } = useGetConfigurationQuery(id);
    const { data: configurations = [], isFetching: loadingList } = useGetConfigurationsQuery();

    const [blocking, setBlocking] = React.useState(false);

    const [update, {isSuccess}] = useUpdateConfigurationMutation();

    const cancel = () => {
        gotoList();
    };

    const gotoList = React.useCallback(() => {
        setBlocking(false);
        setTimeout(() => navigate(`/configurations`), 0);
    }, [navigate]);

    React.useEffect(() => {
        if (isSuccess) {
            gotoList({ refresh: true });
        }
    }, [isSuccess, gotoList]);

    React.useEffect(() => {
        if (loaded) {
            dispatch(configurationReceived(configuration));
        }
    }, [loaded, configuration, dispatch]);

    const prompt = usePrompt(blocking, `message.unsaved-editor`);

    const { resourceId } = configuration;

    return (
        <div className="container-fluid p-3">
            {prompt}
            <section className="section" tabIndex="0">
                <div className="section-header bg-info p-2 text-white">
                    <div className="row justify-content-between">
                        <div className="col-md-12">
                            <span className="lead"><Translate value="label.edit-configuration">Edit configuration set</Translate></span>
                        </div>
                    </div>
                </div>
                <div className="section-body p-4 border border-top-0 border-info">
                    {loadingDetail || loadingList ? 
                    <div className="d-flex justify-content-end flex-fill">
                        <FontAwesomeIcon icon={faSpinner} spin={true} pulse={true} size="lg" />
                    </div>
                    :
                    <Fragment>
                        {configuration && <ConfigurationForm
                            configuration={configuration}
                            configurations={configurations}
                            loading={loadingDetail || loadingList}
                            onSave={(configuration) => update({ id: resourceId, configuration: {
                                ...configuration,
                                resourceId
                            } })}
                            onCancel={() => cancel()} />
                        }
                    </Fragment>
                    }
                </div>
            </section>
        </div>
    );
}