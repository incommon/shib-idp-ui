import React from 'react';
import Spinner from '../../core/components/Spinner';
import { DynamicRegistrationList } from '../../dynamic-registration/component/DynamicRegistrationList';
import { DynamicRegistrationActions } from '../../dynamic-registration/hoc/DynamicRegistrationActions';
import { useGetUnapprovedRegistrationsQuery } from '../../store/dynamic-registration/DynamicRegistrationSlice';

export function ApproveRegistrations () {

    const {data: unApprovedRegistrations, isLoading } = useGetUnapprovedRegistrationsQuery();

    return (
        <DynamicRegistrationActions>
            {({approve}) =>
                <DynamicRegistrationList
                    entities={unApprovedRegistrations}
                    onApprove={(id, approved) => approve({id, approved})}>
                    {isLoading && <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> }
                </DynamicRegistrationList>
            }
        </DynamicRegistrationActions>
    );
}