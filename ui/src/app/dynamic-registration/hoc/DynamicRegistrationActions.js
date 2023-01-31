import React, { Fragment, useMemo } from 'react';
import { useNavigate } from 'react-router';
import { DeleteConfirmation } from '../../core/components/DeleteConfirmation';

import {
    useDeleteDynamicRegistrationMutation,
    useApproveDynamicRegistrationMutation,
    useEnableDynamicRegistrationMutation,
    useChangeDynamicRegistrationGroupMutation,
} from '../../store/dynamic-registration/DynamicRegistrationSlice';

export function DynamicRegistrationActions ({ children }) {

    const navigate = useNavigate();

    const [remove, {isSuccess: isDeleteSuccess}] = useDeleteDynamicRegistrationMutation();
    const [approve] = useApproveDynamicRegistrationMutation();
    const [enable] = useEnableDynamicRegistrationMutation();
    const [changeGroup] = useChangeDynamicRegistrationGroupMutation();


    const api = useMemo(() => ({
        remove,
        approve,
        enable,
        changeGroup
    }), [remove, approve, enable, changeGroup]);

    React.useEffect(() => {
        if (isDeleteSuccess) {
            navigate('/dashboard/dynamic-registration');
        }
    }, [isDeleteSuccess, navigate]);

    return (
        <DeleteConfirmation title={`message.delete-dynamic-registration-title`} body={`message.delete-dynamic-registration-body`}>
            {(block) =>
                <Fragment>{children({
                    ...api,
                    remove: (id, cb) => block(() => remove(id, cb))
                })}</Fragment>
            }
        </DeleteConfirmation>
        
    )
}