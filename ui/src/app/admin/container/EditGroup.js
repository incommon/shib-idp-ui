import React from 'react';
import { useDispatch } from 'react-redux';
import { useParams, useNavigate } from 'react-router-dom';
import Translate from '../../i18n/components/translate';
import { useGroups } from '../hooks';
import { Schema } from '../../form/Schema';
import { FormManager } from '../../form/FormManager';

import { GroupForm } from '../component/GroupForm';
import { GroupProvider } from '../hoc/GroupProvider';
import { createNotificationAction, NotificationTypes } from '../../store/notifications/NotificationSlice';
import { useTranslator } from '../../i18n/hooks';
import { BASE_PATH } from '../../App.constant';
import { usePrompt } from '../../core/hooks/usePrompt';

export function EditGroup({ groups }) {
    const { id } = useParams();

    const notifier = useDispatch();
    const translator = useTranslator();

    const navigate = useNavigate();

    const { put, response, loading } = useGroups();

    const [blocking, setBlocking] = React.useState(false);
    

    async function save(metadata) {
        let toast;
        const resp = await put(``, metadata);
        if (response.ok) {
            gotoDetail({ refresh: true });
            toast = createNotificationAction(`Updated group successfully.`, NotificationTypes.SUCCESS);
        } else {
            toast = createNotificationAction(`${resp.errorCode} - ${translator(resp.errorMessage)}`, NotificationTypes.ERROR);
        }
        if (toast) {
            notifier(toast);
        }
    };

    const cancel = () => {
        gotoDetail();
    };

    const gotoDetail = () => {
        setBlocking(false);
        setTimeout(() => navigate(`/groups`), 0);
    };

    const prompt = usePrompt(blocking, `message.unsaved-editor`);

    return (
        <div className="container-fluid p-3">
            {prompt}
            <section className="section" tabIndex="0">
                <div className="section-header bg-info p-2 text-white">
                    <div className="row justify-content-between">
                        <div className="col-md-12">
                            <span className="lead"><Translate value="label.edit-group">Edit group</Translate></span>
                        </div>
                    </div>
                </div>
                <div className="section-body p-4 border border-top-0 border-info">
                    <GroupProvider id={id}>
                        {(group) =>
                            <Schema path={`/${BASE_PATH}assets/schema/groups/group.json`}>
                                {(schema) => 
                                <>{group && 
                                    <FormManager initial={group}>
                                        {(data, errors) =>
                                            <GroupForm
                                                context={ { groups } }
                                                group={data}
                                                errors={errors}
                                                schema={schema}
                                                loading={loading}
                                                onSave={(data) => save(data)}
                                                onTouched={() => setBlocking(true)}
                                                onCancel={() => cancel()} />}
                                    </FormManager>
                                }</>}
                            </Schema>
                        }
                    </GroupProvider>
                </div>
            </section>
        </div>
    );
}