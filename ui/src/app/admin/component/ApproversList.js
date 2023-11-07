import React from 'react';

export function ApproversList ({ group, children }) {

    const list = React.useMemo(() => {
        if (group.approversList?.length > 0) {
            return group.approversList[0].approverGroupIds;
        }
        return [];
    }, [group]);

    return (<>
        { list.length > 0 ? children(list) : '-' }
    </>)
}