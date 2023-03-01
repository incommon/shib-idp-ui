import { createEntityAdapter, createSlice } from '@reduxjs/toolkit';

import { useSelector } from 'react-redux';

const PropertiesAdapter = createEntityAdapter({
    // Keep the "all IDs" array sorted based on book titles
    sortComparer: (a, b) => a.propertyName.localeCompare(b.propertyName),
    selectId: (prop) => prop.resourceId,
})

export const ConfigurationSlice = createSlice({
    name: 'properties',
    initialState: PropertiesAdapter.getInitialState({
        name: '',
    }),
    reducers: {
        propertyAdded: PropertiesAdapter.addOne,
        configurationReceived(state, { payload: { properties, name } }) {
            PropertiesAdapter.setAll(state, properties);
            state.name = name;
        },
        nameUpdated (state, {payload}) {
            state.name = payload
        },
        propertyUpdated: PropertiesAdapter.updateOne,
        propertyRemoved: PropertiesAdapter.removeOne
    }
});

const selectConfigurationState = state => state.configuration;

export function useConfiguration() {
    const config = useSelector(selectConfigurationState);
    return ({ ...config });
}

export const {
    propertyAdded,
    propertyUpdated,
    propertyRemoved,
    configurationReceived,
    nameUpdated,
} = ConfigurationSlice.actions

export default ConfigurationSlice.reducer;