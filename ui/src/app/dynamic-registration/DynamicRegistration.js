import React from 'react';
import { Routes, Route } from 'react-router-dom';

import { DynamicRegistrationDetail } from './view/DynamicRegistrationDetail';

import { DynamicRegistrationEdit } from './view/DynamicRegistrationEdit';
import { DynamicRegistrationCreate } from './view/DynamicRegistrationCreate';

export function DynamicRegistration () {

    return (
        <div className='container-fluid p-3'>
            <Routes>
                <Route exact path={`new`} element={
                    <DynamicRegistrationCreate />
                } />
                <Route exact path={`:id`} element={
                    <DynamicRegistrationDetail />
                } />
                <Route path={`:id/edit`} element={
                    <DynamicRegistrationEdit />
                } />
            </Routes>
        </div>
    )
}