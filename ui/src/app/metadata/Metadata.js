import React from 'react';
import { Outlet } from 'react-router-dom';
import { MetadataSelector } from './hoc/MetadataSelector';
import { MetadataSchema } from './hoc/MetadataSchema';
import { MetadataXmlLoader } from './hoc/MetadataXmlLoader';


export function Metadata () {

    return (
        <MetadataSelector>
            {(entity, reload) =>
                <MetadataXmlLoader>
                    <MetadataSchema type={entity['@type'] ? entity['@type'] : entity['protocol']}>
                        <Outlet />
                    </MetadataSchema>
                </MetadataXmlLoader>
            }
        </MetadataSelector>
    );
}