import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class CatalogPlacementsAssignment {

    static class Share {
        int x;
        BigInteger y;
        Share(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }

    public static void main(String[] args) throws Exception {
        String filename = "input1.json";  // set your input filename here

        // Step 1: Parse input JSON, decode Y in base, store shares
        List<Share> shares = parseSharesFromJson(filename);

        // Step 2: Read k threshold
        int k = getThresholdK(filename);

        // Step 3: Use the first k shares to reconstruct secret
        List<Share> usableShares = shares.subList(0, k);

        // Step 4: Perform Lagrange Interpolation at x=0 with shares
        double secret = lagrangeInterpolationAtZero(usableShares);

        // Step 5: Print the secret, rounded if integer
        if (secret == Math.floor(secret)) {
            System.out.println((long) secret);
        } else {
            System.out.println(secret);
        }
    }

    private static List<Share> parseSharesFromJson(String filename) throws Exception {
        JSONParser parser = new JSONParser();
        JSONObject data = (JSONObject) parser.parse(new FileReader(filename));

        JSONObject keys = (JSONObject) data.get("keys");
        int n = Integer.parseInt(keys.get("n").toString());

        List<Share> shares = new ArrayList<>();

        // The keys that are numbers represent x values
        for (Object keyObj : data.keySet()) {
            String key = keyObj.toString();
            if ("keys".equals(key)) continue;

            JSONObject entry = (JSONObject) data.get(key);
            int x = Integer.parseInt(key);
            int base = Integer.parseInt(entry.get("base").toString());
            String value = entry.get("value").toString();

            // Decode y from given base using BigInteger
            BigInteger y = new BigInteger(value, base);

            shares.add(new Share(x, y));
        }

        // Sort shares by ascending x for consistency (optional)
        shares.sort(Comparator.comparingInt(share -> share.x));

        return shares;
    }

    private static int getThresholdK(String filename) throws Exception {
        JSONParser parser = new JSONParser();
        JSONObject data = (JSONObject) parser.parse(new FileReader(filename));
        JSONObject keys = (JSONObject) data.get("keys");
        return Integer.parseInt(keys.get("k").toString());
    }

    // Lagrange interpolation P(0) = sum(y_i * \prod_{j != i} (0 - x_j)/(x_i - x_j))
    private static double lagrangeInterpolationAtZero(List<Share> shares) {
        int k = shares.size();
        double secret = 0;

        for (int i = 0; i < k; i++) {
            double xi = shares.get(i).x;
            // Work with double for yi (converted from BigInteger)
            // This might cause precision loss if numbers are huge, but usually acceptable here
            double yi = shares.get(i).y.doubleValue();

            double term = yi;

            for (int j = 0; j < k; j++) {
                if (i != j) {
                    double xj = shares.get(j).x;
                    term = term * (0 - xj) / (xi - xj);
                }
            }
            secret += term;
        }

        return secret;
    }
}
