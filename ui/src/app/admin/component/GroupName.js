import React from 'react';

export function GroupName ({id, groups}) {
    const group = React.useMemo(() => groups.find(g => g.resourceId === id), [id, groups]);

    return (<>{ group.name }</>);
}