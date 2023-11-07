import { createApi } from '@reduxjs/toolkit/query/react';
import { getBaseQuery } from '../baseQuery';
import { createNotificationAction } from '../notifications/NotificationSlice';

export const ConfigurationApi = createApi({
  reducerPath: 'configurationApi',
  tagTypes: ['Configuration'],
  baseQuery: getBaseQuery(),
  endpoints: (builder) => ({
    getConfigurations: builder.query({
        query: () => `/shib/property/set`,
        providesTags: ['Configuration'],
    }),
    getConfiguration: builder.query({
        query: (id) => `/shib/property/set/${id}`,
        providesTags: ['Configuration'],
    }),
    saveConfiguration: builder.mutation({
        query: ({ configuration: body }) => ({
            url: `/shib/property/set`,
            method: 'POST',
            body,
        }),
        invalidatesTags: ['Configuration'],
        async onQueryStarted(
            arg,
            { dispatch, queryFulfilled }
        ) {
            await queryFulfilled;
            dispatch(createNotificationAction(`Added configuration successfully.`));
        },
    }),
    updateConfiguration: builder.mutation({
        query: ({ id, configuration: body }) => ({
            url: `/shib/property/set/${id}`,
            method: 'PUT',
            body,
        }),
        invalidatesTags: ['Configuration'],
        async onQueryStarted(
            arg,
            { dispatch, queryFulfilled }
        ) {
            await queryFulfilled;
            dispatch(createNotificationAction(`Updated configuration successfully.`));
        },
    }),
    deleteConfiguration: builder.mutation({
        query: ({id}) => ({
            url: `/shib/property/set/${id}`,
            method: 'DELETE'
        }),
        invalidatesTags: ['Configuration'],
        async onQueryStarted(
            arg,
            { dispatch, queryFulfilled }
        ) {
            await queryFulfilled;
            dispatch(createNotificationAction(`Deleted configuration successfully.`));
        },
    })
  }),
})

export const {
  useGetConfigurationsQuery,
  useGetConfigurationQuery,
  useDeleteConfigurationMutation,
  useSaveConfigurationMutation,
  useUpdateConfigurationMutation,
} = ConfigurationApi;
