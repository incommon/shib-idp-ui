import React, { useContext } from 'react';
import { MetadataForm } from '../hoc/MetadataFormContext';
import { MetadataEditor } from '../editor/MetadataEditor';
import { MetadataLoaderContext, useMetadataObject } from '../hoc/MetadataSelector';

export function MetadataEdit() {

    const base = useMetadataObject();
    const {reload} = useContext(MetadataLoaderContext);

    return (
        <MetadataForm initial={base}>
            <MetadataEditor current={base} reload={reload} />
        </MetadataForm>
    );
}