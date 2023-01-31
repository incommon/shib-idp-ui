import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { MetadataAttributes } from './hoc/MetadataAttributes';
import { NewAttribute } from './new/NewAttribute';
import { MetadataAttributeEdit } from './view/MetadataAttributeEdit';
import { MetadataAttributeList } from './view/MetadataAttributeList';
import { MetadataAttributeBundles } from './view/MetadataAttributeBundles';
import { NewBundle } from './new/NewBundle';
import { MetadataAttributeBundleEdit } from './view/MetadataAttributeBundleEdit';

export function Attribute() {

    return (
        <Routes>
            <Route path={`list`} element={
                <MetadataAttributes>
                    {(entities, onDelete) =>
                        <MetadataAttributeList entities={entities} onDelete={onDelete} />
                    }
                </MetadataAttributes>
            } />
            <Route path={`new`} element={
                <NewAttribute />
            } />
            <Route path={`:id/edit`} element={
                <MetadataAttributeEdit />
            } />
            <Route exact path={`bundles`} element={
                <MetadataAttributeBundles />
            } />
            <Route exact path={`bundles/new`} element={
                <NewBundle />
            } />
            <Route exact path={`bundles/:id/edit`} element={
                <MetadataAttributeBundleEdit />
            } />
            <Route exact path={``} element={
                <Navigate to={`list`} />
            } />
        </Routes>
    );
}