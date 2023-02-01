import React from 'react';
import { MetadataActions } from '../../admin/container/MetadataActions';
import Spinner from '../../core/components/Spinner';
import SourceList from '../../metadata/domain/source/component/SourceList';
import { useGetUnapprovedSourcesQuery } from '../../store/metadata/SourceSlice';

export function ApproveSources () {

    const {data: unApprovedSources, isFetching: loadingApprovals} = useGetUnapprovedSourcesQuery();

    return (
        <MetadataActions type="source">
            {({approve, remove}) =>
                <SourceList entities={unApprovedSources}
                    onDelete={(id) => remove(id)}
                    onApprove={(s, e) => approve(s, e)}>
                    {loadingApprovals && <div className="d-flex justify-content-center text-primary"><Spinner size="4x" /></div> }
                </SourceList>
            }
        </MetadataActions>
    );
}