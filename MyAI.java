// BEGIN
package j2.review02;

import java.util.ArrayList;
import java.util.Random;

// 課題で作成するリバーシAI
public class MyAI extends AI {

    protected final Random random; // 乱数生成器
    protected Location result; // 計算結果
    protected boolean searchCompleted; // 現在の反復探索が完了したか
    protected int searchDepth; // 現在反復中の探索深さ
	
    // 色colorのプレイヤーのリバーシAIを生成する．
    // timeLimitedFlagがtrueの場合，時間制限が設定されている．
    public MyAI(int color, boolean timeLimitedFlag) {
        super(color, timeLimitedFlag);
        random = new Random();
    }
    
    // 石を打てるマスの数を数える
    protected int countLegalLocations(Board board) {
    	int count = 0;
    	for (var y = 0; y < 8; y++) {
    		for (var x = 0; x < 8; x++) {
    			if (board.isLegal(x,y)) count++;
    		}
    	}
    	return count;
    }

    // 局面boardを評価する．
    protected int evaluate(Board board) {
//        return board.getCount(color);
    	return countLegalLocations(board);
    }

    // 葉の局面boardを評価する．
    // 追加の引数として残りの深さremainingDepthを受け取る．
    protected int evaluateEnd(Board board, int remainingDepth) {
        var c = board.getCount(color);
        var d = c - board.getCount(Board.flip(color));
//        return d > 0 ? c + 1000 * remainingDepth : c - 1000 * remainingDepth;
        if (d > 0) {
            return 1000000 + d * 100 + remainingDepth;
        } else if (d < 0) {
            return -1000000 + d * 100 - remainingDepth;
        } else {
            return 0;
        }
    }
    
    // 制限時間の余裕を確保しながら探索を打ち切る
    protected boolean isTimeExpired() {
        return timeLimitedFlag &&
                getTime() > 0.95 * TIME_LIMIT;
    }

    // マスのリストlocationsの要素をランダムに並べ替える．
    protected void randomizeLocations(ArrayList<Location> locations) {
        var copy = new ArrayList<Location>(locations);
        locations.clear();
        for (var i = copy.size(); i > 0; i--) {
            locations.add(copy.remove(random.nextInt(i)));
        }
    }

    // 評価値を最小化する．
    // 引数として局面board，残りの深さremainingDepthを受け取る．
    protected int minimize(Board board, int remainingDepth, int alpha, int beta) {
        if (remainingDepth == 0) {
            return evaluate(board);
        }
        var locs = board.enumerateLegalLocations();
        randomizeLocations(locs);
        if (locs.size() == 0) {
            board.pass();
            var score = board.isLegal() ?
                maximize(board, remainingDepth - 1, alpha, beta) :
                evaluateEnd(board, remainingDepth);
            board.undo();
            return score;
        }
        var min = Integer.MAX_VALUE;
        for (var i = 0; i < locs.size(); i++) {
            if (Thread.currentThread().isInterrupted()) {
                searchCompleted = false;
                break;
            }
            board.put(locs.get(i));
            var score = maximize(board, remainingDepth - 1, alpha, beta);
            board.undo();
            if (score < min) {
                min = score;
            }
            if (isTimeExpired()) {
                searchCompleted = false;
                break;
            }
            beta = Math.min(beta, min);
            if (alpha >= beta) break;
        }
        return min;
    }

    // 評価値を最大化する．
    // 引数として局面board，残りの深さremainingDepthを受け取る．
    protected int maximize(Board board, int remainingDepth, int alpha, int beta) {
        if (remainingDepth == 0) {
            return evaluate(board);
        }
        var locs = board.enumerateLegalLocations();
        randomizeLocations(locs);
        if (locs.size() == 0) {
            board.pass();
            var score = board.isLegal() ?
                minimize(board, remainingDepth - 1, alpha, beta) :
                evaluateEnd(board, remainingDepth);
            board.undo();
            return score;
        }
        var max = Integer.MIN_VALUE;
        for (var i = 0; i < locs.size(); i++) {
            if (Thread.currentThread().isInterrupted()) {
                searchCompleted = false;
                break;
            }
            board.put(locs.get(i));
            var score = minimize(board, remainingDepth - 1, alpha, beta);
            board.undo();
            if (score > max) {
                max = score;
                if (remainingDepth == searchDepth) {
                    result = locs.get(i);
                }
            }
            if (isTimeExpired()) {
                searchCompleted = false;
                break;
            }
            alpha = Math.max(alpha, max);
            if (alpha >= beta) break;
        }
        return max;
    }
    
    // 局面boardに対する手を計算し，石を置くマスの座標を返す．
    @Override
    public Location compute(Board board) {
    	// 角を優先で取る
        var locs = new ArrayList<Location>();
        for (var y = 0; y < 8; y += 7) {
            for (var x = 0; x < 8; x += 7) {
                var l = new Location(x, y);
                if (board.isLegal(l)) {
                    locs.add(l);
                }
            }
        }
        if (locs.size() > 0) {
            return locs.get(random.nextInt(locs.size()));
        }
        result = null;
        var rootLocations = board.enumerateLegalLocations();
        if (rootLocations.size() > 0) {
            result = rootLocations.get(0);
        }
//        最大64手までの探索をInterective Deepingする
        for (int depth = 1; depth <= 64; depth++) {
            if (isTimeExpired()) {
                break;
            }
            Location previousResult = result;
            searchDepth = depth;
            searchCompleted = true;
            maximize(board, depth,
                    Integer.MIN_VALUE, Integer.MAX_VALUE);

            // 完了した探索の結果だけを採用する
            if (!searchCompleted) {
                result = previousResult;
                break;
            }
        }
        return result;
    }

}
// END