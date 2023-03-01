import React from 'react';

import { useNavigate } from 'react-router-dom';
import Translate from '../../i18n/components/translate';
import { ConfigurationForm } from '../component/ConfigurationForm';
import { usePrompt } from '../../core/hooks/usePrompt';
import { useGetConfigurationsQuery, useSaveConfigurationMutation } from '../../store/configurations/ConfigurationApi';
import { useDispatch } from 'react-redux';
import { configurationReceived } from '../../store/configurations/ConfigurationSlice';

export function NewConfiguration() {
    const navigate = useNavigate();
    const dispatch = useDispatch();

    const [blocking, setBlocking] = React.useState(false);

    const [create, {isSuccess, isLoading: loading}] = useSaveConfigurationMutation();
    const { data: configurations = [] } = useGetConfigurationsQuery();

    const save = React.useCallback(async (configuration) => await create({configuration}), [create]);

    const cancel = () => {
        gotoList();
    };

    const [configuration] = React.useState({});

    const gotoList = React.useCallback(() => {
        setBlocking(false);
        setTimeout(() => navigate(`/configurations`), 0);
    }, [navigate]);

    React.useEffect(() => {
        dispatch(configurationReceived({name: '', properties: []}));
    }, [dispatch]);

    React.useEffect(() => {
        if (isSuccess) {
            gotoList({ refresh: true });
        }
    }, [isSuccess, gotoList]);

    const prompt = usePrompt(blocking, `message.unsaved-editor`);

    return (
        <div className="container-fluid p-3">
            {prompt}
            <section className="section" tabIndex="0">
                <div className="section-header bg-info p-2 text-white">
                    <div className="row justify-content-between">
                        <div className="col-md-12">
                            <span className="lead"><Translate value="label.new-configuration">Create new configuration set</Translate></span>
                        </div>
                    </div>
                </div>
                <div className="section-body p-4 border border-top-0 border-info">
                    <ConfigurationForm
                        configuration={configuration}
                        configurations={configurations}
                        loading={loading}
                        onSave={(data) => save(data)}
                        onCancel={() => cancel()} />
                </div>
            </section>
        </div>
    );
}