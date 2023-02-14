import React from 'react';

import { MetadataForm } from '../hoc/MetadataFormContext';
import { MetadataSourceWizard } from '../wizard/MetadataSourceWizard';
import { MetadataProviderWizard } from '../wizard/MetadataProviderWizard';
import { Wizard } from '../wizard/Wizard';
import { useMetadataEntity } from '../hooks/api';
import { createNotificationAction, NotificationTypes } from '../../store/notifications/NotificationSlice';
import { useNavigate } from 'react-router-dom';
import { useTranslator } from '../../i18n/hooks';
import { useDispatch } from 'react-redux';
import { ShowNavContext } from '../new/NewSource';
import { usePrompt } from '../../core/hooks/usePrompt';

export function MetadataWizard ({type, data, onCallback}) {

    const navigate = useNavigate();
    const translator = useTranslator();
    const { setShowNav } = React.useContext(ShowNavContext);

    const { post, loading, response } = useMetadataEntity(type === 'source' ? 'source' : 'provider');

    const notificationDispatch = useDispatch();

    const [blocking, setBlocking] = React.useState(false);

    const gotoDetail = () => {
        setTimeout(() => {
            navigate(`/dashboard/metadata/manager/${type === 'source' ? 'resolvers' : 'providers'}`);
        }, 1);
    };

    async function save(metadata) {
        await post('', metadata);
        if (response.ok) {
            setBlocking(false);
            gotoDetail();
        } else {
            let msg;
            if (response.status) {
                const { errorCode, errorMessage, cause } = response.data;
                msg = `${errorCode}: ${errorMessage} ${cause ? `-${cause}` : ''}`;
            } else {
                msg = translator('message.session-timeout');
            }
            
            notificationDispatch(createNotificationAction(
                msg,
                NotificationTypes.ERROR
            ));
        }
    }

    const prompt = usePrompt(blocking, `message.unsaved-editor`);

    return (
        <MetadataForm initial={data}>
            {prompt}
            <Wizard starting={type === 'source' ? 'org-info' : 'common'}>
                {type === 'source' ?
                    <MetadataSourceWizard onSave={save} loading={loading} block={setBlocking} onShowNav={ setShowNav } onRestart={onCallback} />
                    :
                    <MetadataProviderWizard onSave={save} loading={loading} block={setBlocking} onRestart={onCallback} />
                }
            </Wizard>
        </MetadataForm>
    );
}