import React from 'react';
import { ProtectRoute } from '../../core/components/ProtectRoute';
import Spinner from '../../core/components/Spinner';
import { DynamicRegistrationList } from '../../dynamic-registration/component/DynamicRegistrationList';
import { DynamicRegistrationActions } from '../../dynamic-registration/hoc/DynamicRegistrationActions';
import { useGetDisabledRegistrationsQuery } from '../../store/dynamic-registration/DynamicRegistrationSlice';

export function EnableRegistrations () {

    const {data: disabledRegistrations, isLoading } = useGetDisabledRegistrationsQuery();

    return (
        <ProtectRoute redirectTo="/dashboard">
            <DynamicRegistrationActions>
                {({enable}) =>
                    <DynamicRegistrationList
                        entities={disabledRegistrations}
                        onEnable={(id, enabled) => {
                            console.log(id, enabled)
                            enable({ id, enabled });
                        }}>
                        {isLoading && <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> }
                    </DynamicRegistrationList>
                }
            </DynamicRegistrationActions>
        </ProtectRoute>
    );
}