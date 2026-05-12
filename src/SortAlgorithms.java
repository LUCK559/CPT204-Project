import java.util.List;

public final class SortAlgorithms {
    private SortAlgorithms() {
    }

    // Primary: priorityScore desc; Secondary: locationId asc
    public static int compareCandidates(Candidate a, Candidate b) {
        int byScore = Integer.compare(b.getPriorityScore(), a.getPriorityScore());
        if (byScore != 0) {
            return byScore;
        }
        return a.getLocationId().compareTo(b.getLocationId());
    }

    public static void bubbleSort(List<Candidate> list) {
        int n = list.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                if (compareCandidates(list.get(j), list.get(j + 1)) > 0) {
                    Candidate tmp = list.get(j);
                    list.set(j, list.get(j + 1));
                    list.set(j + 1, tmp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void quickSort(List<Candidate> list) {
        quickSort(list, 0, list.size() - 1);
    }

    private static void quickSort(List<Candidate> list, int low, int high) {
        if (low < high) {
            int p = partition(list, low, high);
            quickSort(list, low, p - 1);
            quickSort(list, p + 1, high);
        }
    }

    private static int partition(List<Candidate> list, int low, int high) {
        Candidate pivot = list.get(high);
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (compareCandidates(list.get(j), pivot) <= 0) {
                i++;
                swap(list, i, j);
            }
        }
        swap(list, i + 1, high);
        return i + 1;
    }

    public static void mergeSort(List<Candidate> list) {
        if (list.size() <= 1) {
            return;
        }
        Candidate[] aux = new Candidate[list.size()];
        mergeSort(list, aux, 0, list.size() - 1);
    }

    private static void mergeSort(List<Candidate> list, Candidate[] aux, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(list, aux, left, mid);
        mergeSort(list, aux, mid + 1, right);
        merge(list, aux, left, mid, right);
    }

    private static void merge(List<Candidate> list, Candidate[] aux, int left, int mid, int right) {
        for (int i = left; i <= right; i++) {
            aux[i] = list.get(i);
        }

        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            if (compareCandidates(aux[i], aux[j]) <= 0) {
                list.set(k++, aux[i++]);
            } else {
                list.set(k++, aux[j++]);
            }
        }
        while (i <= mid) {
            list.set(k++, aux[i++]);
        }
        while (j <= right) {
            list.set(k++, aux[j++]);
        }
    }

    private static void swap(List<Candidate> list, int i, int j) {
        if (i == j) {
            return;
        }
        Candidate temp = list.get(i);
        list.set(i, list.get(j));
        list.set(j, temp);
    }
}
