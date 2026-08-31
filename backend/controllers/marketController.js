const marketService = require("../services/marketService");

/**
 * Controller for APMC Mandi endpoints
 */
exports.getAllMarkets = async (req, res, next) => {
  try {
    const markets = await marketService.getAllMarkets();
    res.status(200).json({
      success: true,
      count: markets.length,
      data: markets
    });
  } catch (error) {
    next(error);
  }
};

exports.getMarketById = async (req, res, next) => {
  try {
    const { id } = req.params;
    const market = await marketService.getMarketById(id);

    if (!market) {
      return res.status(404).json({
        success: false,
        message: `Market with id/name '${id}' not found`
      });
    }

    res.status(200).json({
      success: true,
      data: market
    });
  } catch (error) {
    next(error);
  }
};
