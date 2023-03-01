import { createApi } from '@reduxjs/toolkit/query/react';
import { getBaseQuery } from '../baseQuery';

export const PropertyApi = createApi({
  reducerPath: 'propertyApi',
  tagTypes: ['Property'],
  baseQuery: getBaseQuery(),
  endpoints: (builder) => ({
    getProperties: builder.query({
      query: () => `/shib/properties`,
      providesTags: ['Property'],
      transformResponse: (properties) => properties.map((p) => !p.category || p.category === '?' ? { ...p, category: 'Misc' } : p)
    }),
  }),
})

export const {
  useGetPropertiesQuery
} = PropertyApi;
