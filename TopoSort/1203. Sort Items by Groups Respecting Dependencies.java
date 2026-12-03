class Solution {
    List<Integer> topoSort(
            List<List<Integer>> graph,
            int[] indegree) {

        Queue<Integer> q = new LinkedList<>();

        for (int i = 0; i < indegree.length; i++) {
            if (indegree[i] == 0) {
                q.offer(i);
            }
        }

        List<Integer> order = new ArrayList<>();

        while (!q.isEmpty()) {

            int u = q.poll();
            order.add(u);

            for (int v : graph.get(u)) {

                indegree[v]--;

                if (indegree[v] == 0) {
                    q.offer(v);
                }
            }
        }

        return order;
    }
    public int[] sortItems(int n, int m, int[] group, List<List<Integer>> beforeItems) {
        // 1. Assign unique groups to ungrouped items
        int totalGroups = m;

        for (int i = 0; i < n; i++) {
            if (group[i] == -1) {
                group[i] = totalGroups++;
            }
        }

        // 2. Create graphs
        List<List<Integer>> groupGraph = new ArrayList<>();
        List<List<Integer>> itemGraph = new ArrayList<>();

        for (int i = 0; i < totalGroups; i++) {
            groupGraph.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            itemGraph.add(new ArrayList<>());
        }

        int[] groupIndegree = new int[totalGroups];
        int[] itemIndegree = new int[n];

        // 3. Build dependencies
        for (int v = 0; v < n; v++) {

            for (int u : beforeItems.get(v)) {

                if (group[u] == group[v]) {

                    // Same group: item dependency
                    itemGraph.get(u).add(v);
                    itemIndegree[v]++;

                } else {

                    // Different groups: group dependency
                    groupGraph.get(group[u]).add(group[v]);
                    groupIndegree[group[v]]++;
                }
            }
        }

        // 4. Store items belonging to each group
        List<List<Integer>> groups = new ArrayList<>();

        for (int i = 0; i < totalGroups; i++) {
            groups.add(new ArrayList<>());
        }

        for (int i = 0; i < n; i++) {
            groups.get(group[i]).add(i);
        }

        // 5. Topological sort of groups
        List<Integer> groupOrder =
                topoSort(groupGraph, groupIndegree);

        if (groupOrder.size() != totalGroups) {
            return new int[0];
        }

        // 6. Topological sort items group by group
        List<Integer> ans = new ArrayList<>();

        for (int g : groupOrder) {

            List<Integer> items = groups.get(g);

            if (items.isEmpty()) {
                continue;
            }

            // Queue contains only items of current group
            Queue<Integer> q = new LinkedList<>();

            for (int item : items) {
                if (itemIndegree[item] == 0) {
                    q.offer(item);
                }
            }

            int count = 0;

            while (!q.isEmpty()) {

                int u = q.poll();

                ans.add(u);
                count++;

                for (int v : itemGraph.get(u)) {

                    itemIndegree[v]--;

                    if (itemIndegree[v] == 0) {
                        q.offer(v);
                    }
                }
            }

            // Cycle inside this group
            if (count != items.size()) {
                return new int[0];
            }
        }

        return ans.stream()
                  .mapToInt(Integer::intValue)
                  .toArray();
    }
}
