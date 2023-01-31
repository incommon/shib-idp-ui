import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { MetadataOptions } from './view/MetadataOptions';
import { MetadataDetail } from './component/MetadataDetail';
import { MetadataHistory } from './view/MetadataHistory';
import { MetadataSelector } from './hoc/MetadataSelector';
import { MetadataSchema } from './hoc/MetadataSchema';
import { MetadataXmlLoader } from './hoc/MetadataXmlLoader';
import { MetadataXml } from './view/MetadataXml';
import { MetadataComparison } from './view/MetadataComparison';
import { MetadataVersion } from './view/MetadataVersion';
import { MetadataEdit } from './view/MetadataEdit';
import { MetadataRestore } from './view/MetadataRestore';
import { MetadataConfirmRestore } from './view/MetadataConfirmRestore';

export function Metadata () {

    return (
        <MetadataSelector>
            {(entity, reload) =>
                <MetadataXmlLoader>
                    <MetadataSchema type={entity['@type'] ? entity['@type'] : entity['protocol']}>
                        <Routes>
                            <Route path={`configuration/options`} element={
                                <MetadataDetail>
                                    <MetadataOptions reload={reload}></MetadataOptions>
                                </MetadataDetail>
                            } />
                            <Route path={`configuration/xml`} element={
                                <MetadataDetail>
                                    <MetadataXml></MetadataXml>
                                </MetadataDetail>
                            } />
                            <Route path={`configuration/history`} element={
                                <MetadataDetail>
                                    <MetadataHistory></MetadataHistory>
                                </MetadataDetail>
                            } />
                            <Route path={`configuration/compare`} element={
                                <MetadataDetail>
                                    <MetadataComparison></MetadataComparison>
                                </MetadataDetail>
                            } />
                            <Route path={`configuration/version/:versionId/options`} element={
                                <MetadataDetail>
                                    <MetadataVersion></MetadataVersion>
                                </MetadataDetail>
                            } />
                            <Route path={`edit/:section`} element={
                                <MetadataEdit reload={reload} />
                            } />
                            <Route path={`restore/:versionId/:section`} exact element={
                                <MetadataConfirmRestore />
                            } />
                            <Route path={`restore/:versionId/:section/edit`} element={
                                <MetadataRestore />
                            } />
                            {<Route exact path={``} element={
                                <Navigate to={`configuration/options`} />
                            } />}
                        </Routes>
                    </MetadataSchema>
                </MetadataXmlLoader>
            }
        </MetadataSelector>
    );
}