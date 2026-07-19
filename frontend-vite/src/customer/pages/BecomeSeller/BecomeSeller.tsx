import { Alert, Button, Snackbar } from "@mui/material";
import { useEffect, useState, useTransition } from "react";
// import BecomeSellerFormStep1 from "./BecomeSellerFormStep1";
// import BecomeSellerFormStep3 from "./BecomeSellerFormStep3";
// import BecomeSellerFormStep2 from "./BecomeSellerFormStep2";
// import BecomeSellerFormStep4 from "./BecomeSellerFormStep4";
import { useAppSelector } from "../../../Redux Toolkit/Store";
import SellerLoginForm from "./SellerLoginForm";
// import { useLocation } from "react-router-dom";
import SellerAccountForm from "./SellerAccountForm";
import { useTranslation } from "react-i18next";

const BecomeSeller = () => {
  // const [activeStep, setActiveStep] = useState(0);
  // const dispatch = useAppDispatch();
  // const location = useLocation();
  const [isLoginPage, setIsLoginPage] = useState(false);
  const { sellerAuth } = useAppSelector(store => store)

  const handleCloseSnackbar = () => setSnackbarOpen(false)
  const [snackbarOpen, setSnackbarOpen] = useState(false);
 const { t } = useTranslation();

  useEffect(() => {

    if (sellerAuth.sellerCreated || sellerAuth.error || sellerAuth.otpSent) {
      setSnackbarOpen(true);
      console.log("store ", sellerAuth.error)
    }

  }, [sellerAuth.sellerCreated, sellerAuth.error, sellerAuth.otpSent])

  return (
    <div className="grid md:gap-10 grid-cols-3 min-h-screen ">
      <section className="lg:col-span-1 md:col-span-2 col-span-3  p-10 shadow-lg rounded-b-md">

        {!isLoginPage ?
          <SellerAccountForm /> :
          <SellerLoginForm />
        }

        <div className='mt-10 space-y-2'>
          <h1 className='text-center text-sm font-medium'>{isLoginPage ? t("dontHaveAccount") : t("alreadyHaveAccount")} </h1>
          <Button onClick={() => setIsLoginPage(!isLoginPage)} fullWidth sx={{ py: "11px" }} variant='outlined'> {isLoginPage ? t("register") : t("login")}</Button>  
        </div>

      </section>
      <section className=" hidden md:col-span-1 md:flex  lg:col-span-2  justify-center items-center">
        <div className="lg:w-[70%] px-5 space-y-10">
          <div className="borderr rounded-md space-y-2 font-bold text-center">
            <p className=" text-2xl">{t("joinMarketplace")}</p>
            <p className="text-lg text-teal-500">{t("boostSales")}</p>
          </div>

          <img className="" src={"/seller1.png"} alt="" />

        </div>


      </section>


      <Snackbar
        anchorOrigin={{ vertical: "top", horizontal: "right" }}
        open={snackbarOpen} autoHideDuration={6000}
        onClose={handleCloseSnackbar}
      >
        <Alert
          onClose={handleCloseSnackbar}
          severity={sellerAuth.error ? "error" : "success"}
          variant="filled"
          sx={{ width: '100%' }}
        >
          {sellerAuth.error ? sellerAuth.error : sellerAuth.sellerCreated ? sellerAuth.sellerCreated : t("otpSent")}
        </Alert>
      </Snackbar>
    </div>
  );
};

export default BecomeSeller;
