import React from 'react';
import { MetadataActions } from '../../admin/container/MetadataActions';
import { ProtectRoute } from '../../core/components/ProtectRoute';
import Spinner from '../../core/components/Spinner';
import SourceList from '../../metadata/domain/source/component/SourceList';
import { useGetDisabledSourcesQuery } from '../../store/metadata/SourceSlice';

export function EnableSources () {

    const {data: disabledSources, isFetching: loadingSources} = useGetDisabledSourcesQuery();

    return (
        <ProtectRoute redirectTo="/dashboard">
            <MetadataActions type="source">
                {({enable, remove}) =>
                    <SourceList entities={disabledSources}
                        onDelete={(id) => remove(id)}
                        onEnable={(s, e) => enable(s, e)}>
                        {loadingSources && <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> }
                    </SourceList>
                }
            </MetadataActions>
        </ProtectRoute>
    );
}