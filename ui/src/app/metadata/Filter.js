import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { MetadataFilterList } from './editor/MetadataFilterList';
import MetadataFilterSelector from './hoc/MetadataFilterSelector';
import MetadataSchema from './hoc/MetadataSchema';
import MetadataSelector from './hoc/MetadataSelector';
import { NewFilter } from './new/NewFilter';
import { EditFilter } from './view/EditFilter';

export function Filter() {

    return (
        <Routes>
            <Route path={`list`} element={
                <MetadataSelector type="provider">
                    {(entity) =>
                        <MetadataSchema type={entity['@type']}>
                            <MetadataFilterList />
                        </MetadataSchema>
                    }
                </MetadataSelector>
            } />
            <Route path={`new/:section`} element={
                <NewFilter />
            } />
            <Route path={`:filterId/edit/:section`} element={
                <MetadataFilterSelector>
                    <EditFilter />
                </MetadataFilterSelector>
            } />
            <Route exact path={`new`} element={
                <Navigate to={`common`} />
            } />
        </Routes>
    );
}