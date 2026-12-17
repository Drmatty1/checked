class Solution {

    private void update(int[] bit, int maxIdx, int idx, int delta) {
        while (idx <= maxIdx) {
            bit[idx] += delta;
            idx += idx & -idx;
        }
    }
    private int query(int[] bit, int idx) {
        int sum = 0;
        while (idx > 0) {
            sum += bit[idx];
            idx -= idx & -idx;
        }
        return sum;
    }
    // First index in sorted[0..len-1] with value > target
    private int upperBound(int[] sorted, int len, long target) {
        int lo = 0, hi = len;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (sorted[mid] <= target) {
                lo = mid + 1;
            } else {
                hi = mid;
            }
        }
        return lo;
    }
    public int reversePairs(int[] nums) {
        int n = nums.length;

        // 1. Coordinate compression: sort & deduplicate nums
        int[] sorted = nums.clone();
        Arrays.sort(sorted);

        int m = 0;
        for (int i = 0; i < n; i++) {
            if (i == 0 || sorted[i] != sorted[i - 1]) {
                sorted[m++] = sorted[i];
            }
        }

        int[] bit = new int[m + 1];
        int count = 0;

        // 2. Sweep left to right
        for (int j = 0; j < n; j++) {
            // Number of distinct values <= 2L * nums[j]
            int pos = upperBound(sorted, m, 2L * nums[j]);

            // (total elements seen so far) - (elements <= 2L * nums[j])
            count += j - query(bit, pos);

            // Insert current element at its 1-based compressed rank
            int rank = Arrays.binarySearch(sorted, 0, m, nums[j]) + 1;
            update(bit, m, rank, 1);
        }

        return count;
    }


    private int sol_1(int[] nums) {
        if (nums == null || nums.length < 2) return 0;
        int[] temp = new int[nums.length];
        return mergeSort(nums, temp, 0, nums.length - 1);
    }

    private int mergeSort(int[] nums, int[] temp, int left, int right) {
        if (left >= right) return 0;

        int mid = left + (right - left) / 2;
        int count = mergeSort(nums, temp, left, mid)
                  + mergeSort(nums, temp, mid + 1, right);

        // 1. Linear two-pointer counting pass across sorted halves
        int j = mid + 1;
        for (int i = left; i <= mid; i++) {
            while (j <= right && (long) nums[i] > 2L * nums[j]) {
                j++;
            }
            count += (j - (mid + 1));
        }

        // 2. Standard ascending merge
        merge(nums, temp, left, mid, right);
        return count;
    }

    private void merge(int[] nums, int[] temp, int left, int mid, int right) {
        int i = left, j = mid + 1, k = left;

        while (i <= mid && j <= right) {
            if (nums[i] <= nums[j]) {
                temp[k++] = nums[i++];
            } else {
                temp[k++] = nums[j++];
            }
        }
        while (i <= mid) temp[k++] = nums[i++];
        while (j <= right) temp[k++] = nums[j++];

        for (int idx = left; idx <= right; idx++) {
            nums[idx] = temp[idx];
        }
    }
}
