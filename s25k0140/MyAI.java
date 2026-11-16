// BEGIN
package j2.review02.s25k0140;

import java.util.ArrayList;
import java.util.Random;

import j2.review02.AI;
import j2.review02.Board;
import j2.review02.Location;

// 課題で作成するリバーシAI
public class MyAI extends AI {

	protected final int depthLimit = 9; // 探索の深さ制限
    protected final Random random; // 乱数生成器
    protected Location result; // 計算結果
	
    // 色colorのプレイヤーのリバーシAIを生成する．
    // timeLimitedFlagがtrueの場合，時間制限が設定されている．
    // 追加の引数として探索の深さ制限depthLimitを受け取る．
    public MyAI(int color, boolean timeLimitedFlag) {
        super(color, timeLimitedFlag);
        random = new Random();
    }

    // 局面boardを評価する．
    protected int evaluate(Board board) {
        return board.getCount(color);
//    	return board.enumerateLegalLocations().size();
    }

    // 葉の局面boardを評価する．
    // 追加の引数として残りの深さremainingDepthを受け取る．
    protected int evaluateEnd(Board board, int remainingDepth) {
        var c = board.getCount(color);
        var d = c - board.getCount(Board.flip(color));
        return d > 0 ? c + 1000 * remainingDepth : c - 1000 * remainingDepth;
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
            board.put(locs.get(i));
            var score = maximize(board, remainingDepth - 1, alpha, beta);
            board.undo();
            if (score < min) {
                min = score;
            }
            if (timeLimitedFlag && remainingDepth >= 4 &&
                    getTime() > 0.95 * TIME_LIMIT) {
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
            board.put(locs.get(i));
            var score = minimize(board, remainingDepth - 1, alpha, beta);
            board.undo();
            if (score > max) {
                max = score;
                if (remainingDepth == depthLimit) {
                    result = locs.get(i);
                }
            }
            alpha = Math.max(alpha, max);
            if (alpha >= beta) break;
            if (timeLimitedFlag && remainingDepth >= 4 &&
                    getTime() > 0.95 * TIME_LIMIT) {
                break;
            }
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
        maximize(board, depthLimit, Integer.MIN_VALUE, Integer.MAX_VALUE);
        return result;
    }

}
// END