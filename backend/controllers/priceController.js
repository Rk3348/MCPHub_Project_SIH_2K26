const marketService = require("../services/marketService");
const priceSyncJob = require("../jobs/priceSyncJob");

/**
 * Controller for Price & Intelligence endpoints
 */
exports.getAllPrices = async (req, res, next) => {
  try {
    const { cropId, marketId } = req.query;
    const prices = await marketService.getAllPrices({ cropId, marketId });

    res.status(200).json({
      success: true,
      count: prices.length,
      data: prices
    });
  } catch (error) {
    next(error);
  }
};

exports.getPricesByCrop = async (req, res, next) => {
  try {
    const { cropId } = req.params;
    const result = await marketService.getPricesByCrop(cropId);

    if (!result) {
      return res.status(404).json({
        success: false,
        message: `Crop with id '${cropId}' not found`
      });
    }

    res.status(200).json({
      success: true,
      data: result
    });
  } catch (error) {
    next(error);
  }
};

exports.getPriceHistory = async (req, res, next) => {
  try {
    const { cropId } = req.params;
    const result = await marketService.getPriceHistoryByCrop(cropId);

    if (!result) {
      return res.status(404).json({
        success: false,
        message: `Crop with id '${cropId}' not found for price history`
      });
    }

    res.status(200).json({
      success: true,
      data: result
    });
  } catch (error) {
    next(error);
  }
};

exports.getMarketComparison = async (req, res, next) => {
  try {
    const { cropId } = req.params;
    const { origin } = req.query;
    const result = await marketService.getMarketComparison(cropId, origin);

    if (!result) {
      return res.status(404).json({
        success: false,
        message: `Crop with id '${cropId}' not found for market comparison`
      });
    }

    res.status(200).json({
      success: true,
      data: result
    });
  } catch (error) {
    next(error);
  }
};

/**
 * Trigger manual price synchronization from real external market API
 * POST /api/prices/sync
 */
exports.syncPrices = async (req, res, next) => {
  try {
    const { state, limit } = req.body || {};
    const result = await priceSyncJob.runSync({
      trigger: "manual_request",
      state,
      limit
    });

    res.status(200).json(result);
  } catch (error) {
    next(error);
  }
};
